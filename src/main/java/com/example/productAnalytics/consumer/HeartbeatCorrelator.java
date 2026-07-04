package com.example.productAnalytics.consumer;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bridges the request thread (producer side) and the Kafka listener thread (consumer side)
 * so a heartbeat can block until its own published event has been consumed.
 */
@Component
public class HeartbeatCorrelator {
    private final Map<String, CompletableFuture<Void>> pending = new ConcurrentHashMap<>();

    /** Called on the request thread before publishing; returns a future completed once the event is consumed. */
    public CompletableFuture<Void> register(String correlationId) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        pending.put(correlationId, future);
        return future;
    }

    /** Called on the consumer thread when a heartbeat event arrives. */
    public void complete(String correlationId) {
        CompletableFuture<Void> future = pending.remove(correlationId);
        if (future != null) future.complete(null);
    }

    /** Drops a registration that will never be completed (timeout / failure) to avoid leaking futures. */
    public void cancel(String correlationId) {
        pending.remove(correlationId);
    }
}
