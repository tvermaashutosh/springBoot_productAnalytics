package com.example.productAnalytics.consumer;

import com.example.productAnalytics.dto.HeartbeatEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class HeartbeatConsumer {

    @KafkaListener(
            topics = "${spring.kafka.topic.heartbeat}",
            groupId = "${spring.kafka.consumer.heartbeat.group.id}",
            containerFactory = "heartbeatKafkaListenerContainerFactory",
            concurrency = "1"
    )
    public void consume(@Payload HeartbeatEvent event, Acknowledgment ack) {
        ack.acknowledge();
        log.info("Consumed 1 heartbeat record, lastModified: {}", event.getLastModified());
    }
}
