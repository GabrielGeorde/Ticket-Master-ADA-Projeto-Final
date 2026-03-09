package com.example.orderservice.dto;

public record OrderBatchProcessResponse(
        int processedEvents,
        double totalAmount,
        long distinctEventIds,
        int pendingEvents
) {
}
