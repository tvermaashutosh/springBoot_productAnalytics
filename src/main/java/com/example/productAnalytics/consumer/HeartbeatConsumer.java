package com.example.productAnalytics.consumer;

import com.example.productAnalytics.dto.HeartbeatEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HeartbeatConsumer {
    private final HeartbeatCorrelator correlator;

    @KafkaListener(
            topics = "${spring.kafka.topic.heartbeat}",
            groupId = "${spring.kafka.consumer.heartbeat.group.id}",
            containerFactory = "heartbeatKafkaListenerContainerFactory",
            concurrency = "1"
    )
    public void consume(@Payload HeartbeatEvent event, Acknowledgment ack) {
        // Shared topic: only heartbeat events are ours; ack (advance offset) and skip the rest.
        if (!HeartbeatEvent.class.getSimpleName().equals(event.getClazz())) {
            ack.acknowledge();
            return;
        }

        ack.acknowledge();
        log.info("Consumed 1 heartbeat record, lastModified: {}", event.getLastModified());
        correlator.complete(event.getCorrelationId());
    }
}
