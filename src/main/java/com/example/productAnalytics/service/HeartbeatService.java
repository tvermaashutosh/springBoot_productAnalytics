package com.example.productAnalytics.service;

import com.example.productAnalytics.consumer.HeartbeatCorrelator;
import com.example.productAnalytics.dto.HeartbeatEvent;
import com.example.productAnalytics.model.Heartbeat;
import com.example.productAnalytics.producer.HeartbeatProducer;
import com.example.productAnalytics.repository.HeartbeatRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Service
public class HeartbeatService {
    private static final int FIXED_ID = 0;
    private static final long KAFKA_ROUND_TRIP_TIMEOUT_SECONDS = 10;

    private final HeartbeatRepository heartbeatRepository;
    private final HeartbeatProducer heartbeatProducer;
    private final HeartbeatCorrelator correlator;
    private final RestClient llm;
    private final String model;

    public HeartbeatService(HeartbeatRepository heartbeatRepository,
                            HeartbeatProducer heartbeatProducer,
                            HeartbeatCorrelator correlator,
                            RestClient llm,
                            @Value("${spring.llm.model}") String model) {
        this.heartbeatRepository = heartbeatRepository;
        this.heartbeatProducer = heartbeatProducer;
        this.correlator = correlator;
        this.llm = llm;
        this.model = model;
    }

    public Map<String, Object> ping() {
        Heartbeat heartbeat = heartbeatRepository.findById(FIXED_ID)
                .orElseGet(() -> {
                    Heartbeat h = new Heartbeat();
                    h.setId(FIXED_ID);
                    return h;
                });

        // Force a field change so Hibernate marks the entity dirty and issues an UPDATE;
        // @UpdateTimestamp only refreshes last_modified when a real UPDATE is emitted.
        heartbeat.setLastModified(LocalDateTime.now());
        LocalDateTime lastModified = heartbeatRepository.save(heartbeat).getLastModified();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("lastModified", lastModified);
        result.put("llm", pingLlm());
        result.put("kafka", pingKafka(lastModified));
        return result;
    }

    // Keeps the LLM provider (Groq) warm so the API key/project is not deactivated for inactivity.
    private String pingLlm() {
        try {
            Map<String, Object> body = Map.of(
                    "model", model,
                    "messages", List.of(Map.of("role", "user", "content", "Reply with exactly one word: pong")),
                    "max_tokens", 5
            );

            Map res = llm.post()
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            List<Map<String, Object>> choices = (List<Map<String, Object>>) res.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");

            return (String) message.get("content");
        } catch (Exception e) {
            log.error("LLM heartbeat ping failed", e);
            return "unreachable: " + e.getMessage();
        }
    }

    // Publishes a heartbeat event and blocks until our own consumer has processed it,
    // proving the full publish -> consume round-trip (keeps the Aiven broker + consumer warm).
    private Map<String, Object> pingKafka(LocalDateTime lastModified) {
        String correlationId = UUID.randomUUID().toString();
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("correlationId", correlationId);

        long start = System.currentTimeMillis();
        CompletableFuture<Void> roundTrip = correlator.register(correlationId);
        try {
            heartbeatProducer.produce(new HeartbeatEvent(lastModified.toString(), correlationId));
            roundTrip.get(KAFKA_ROUND_TRIP_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            status.put("status", "ok");
        } catch (TimeoutException e) {
            correlator.cancel(correlationId);
            log.error("Kafka heartbeat round-trip timed out after {}s, correlationId: {}",
                    KAFKA_ROUND_TRIP_TIMEOUT_SECONDS, correlationId);
            status.put("status", "timeout");
        } catch (InterruptedException e) {
            correlator.cancel(correlationId);
            Thread.currentThread().interrupt();
            log.error("Kafka heartbeat round-trip interrupted, correlationId: {}", correlationId);
            status.put("status", "interrupted");
        } catch (Exception e) {
            correlator.cancel(correlationId);
            log.error("Kafka heartbeat round-trip failed, correlationId: {}", correlationId, e);
            status.put("status", "failed: " + e.getMessage());
        } finally {
            status.put("roundTripMs", System.currentTimeMillis() - start);
        }
        return status;
    }
}
