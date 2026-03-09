package com.example.orderservice.service;

import java.time.Instant;

public record OrderBatchSummary(
        int processedEvents,
        double totalAmount,
        long distinctEventIds,
        Instant processedAt
) {
    public static OrderBatchSummary empty() {
        return new OrderBatchSummary(0, 0.0, 0, Instant.now());
    }
}
