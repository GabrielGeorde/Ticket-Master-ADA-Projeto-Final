package com.example.orderservice.dto;

public record OrderBatchStatusResponse(
        int pendingEvents,
        int processedBatches,
        int lastBatchEvents,
        double lastBatchTotalAmount,
        long lastBatchDistinctEventIds
) {
}
