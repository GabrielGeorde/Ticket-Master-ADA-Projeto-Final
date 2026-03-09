package com.example.orderservice.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class OrderBatchProcessor {

    private final OrderEventStream eventStream;
    private final List<OrderBatchSummary> history = new CopyOnWriteArrayList<>();

    public OrderBatchProcessor(OrderEventStream eventStream) {
        this.eventStream = eventStream;
    }

    public OrderBatchSummary processNextBatch(int maxItems) {
        List<OrderStreamEvent> events = eventStream.drain(maxItems);
        if (events.isEmpty()) {
            return OrderBatchSummary.empty();
        }

        double totalAmount = events.stream()
                .mapToDouble(OrderStreamEvent::amount)
                .sum();

        long distinctEventIds = events.stream()
                .map(OrderStreamEvent::eventId)
                .distinct()
                .count();

        OrderBatchSummary summary = new OrderBatchSummary(
                events.size(),
                totalAmount,
                distinctEventIds,
                java.time.Instant.now()
        );
        history.add(summary);
        return summary;
    }

    public int pendingEvents() {
        return eventStream.pendingCount();
    }

    public int processedBatches() {
        return history.size();
    }

    public Optional<OrderBatchSummary> lastBatch() {
        if (history.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(history.get(history.size() - 1));
    }
}
