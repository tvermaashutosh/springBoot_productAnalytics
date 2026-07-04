package com.example.productAnalytics.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class HeartbeatEvent {
    String clazz;
    String lastModified;

    public HeartbeatEvent(String lastModified) {
        this.clazz = getClass().getSimpleName();
        this.lastModified = lastModified;
    }
}
