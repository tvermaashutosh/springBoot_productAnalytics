package com.example.productAnalytics.service;

import com.example.productAnalytics.model.Heartbeat;
import com.example.productAnalytics.repository.HeartbeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class HeartbeatService {
    private static final int FIXED_ID = 0;

    private final HeartbeatRepository heartbeatRepository;

    public LocalDateTime ping() {
        Heartbeat heartbeat = heartbeatRepository.findById(FIXED_ID)
                .orElseGet(() -> {
                    Heartbeat h = new Heartbeat();
                    h.setId(FIXED_ID);
                    return h;
                });

        return heartbeatRepository.save(heartbeat).getLastModified();
    }
}
