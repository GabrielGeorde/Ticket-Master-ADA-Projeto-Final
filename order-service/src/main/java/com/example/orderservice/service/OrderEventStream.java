package com.example.orderservice.service;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class OrderEventStream {

    private final Queue<OrderStreamEvent> queue = new ConcurrentLinkedQueue<>();

    public void publish(OrderStreamEvent event) {
        queue.add(event);
    }

    public List<OrderStreamEvent> drain(int maxItems) {
        if (maxItems <= 0) {
            throw new IllegalArgumentException("Tamanho do lote deve ser maior que zero");
        }

        List<OrderStreamEvent> batch = new ArrayList<>(Math.min(maxItems, queue.size()));
        while (batch.size() < maxItems) {
            OrderStreamEvent next = queue.poll();
            if (next == null) {
                break;
            }
            batch.add(next);
        }
        return batch;
    }

    public int pendingCount() {
        return queue.size();
    }
}
