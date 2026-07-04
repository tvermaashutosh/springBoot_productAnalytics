package com.example.productAnalytics.producer;

import com.example.productAnalytics.dto.HeartbeatEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class HeartbeatProducer {
    private final KafkaTemplate<String, HeartbeatEvent> kafkaTemplate;
    private final String topic;

    public HeartbeatProducer(KafkaTemplate<String, HeartbeatEvent> kafkaTemplate,
                             @Value("${spring.kafka.topic.heartbeat}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void produce(HeartbeatEvent event) {
        try {
            kafkaTemplate.send(topic, event).get(3, TimeUnit.SECONDS);
            log.info("Produced 1 heartbeat record, lastModified: {}", event.getLastModified());
        } catch (Exception e) {
            log.error("Error producing heartbeat, lastModified: {}", event.getLastModified(), e);
            throw new RuntimeException("Kafka heartbeat failed", e);
        }
    }
}
