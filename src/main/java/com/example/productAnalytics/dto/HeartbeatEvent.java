package com.example.productAnalytics.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class HeartbeatEvent {
    String clazz;
    String lastModified;
    String correlationId;

    public HeartbeatEvent(String lastModified, String correlationId) {
        this.clazz = getClass().getSimpleName();
        this.lastModified = lastModified;
        this.correlationId = correlationId;
    }
}
