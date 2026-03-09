package com.example.orderservice.behavior;

import com.example.orderservice.service.OrderBatchProcessor;
import com.example.orderservice.service.OrderBatchSummary;
import com.example.orderservice.service.OrderEventStream;
import com.example.orderservice.service.OrderStreamEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderBatchBehaviorTests {

    @Test
    void givenPedidosNoStream_whenBatchEProcessado_thenResumoRefletePedidosProcessados() {
        OrderEventStream stream = new OrderEventStream();
        OrderBatchProcessor processor = new OrderBatchProcessor(stream);

        stream.publish(new OrderStreamEvent("pedido-1", 10L, 120.0, Instant.now()));
        stream.publish(new OrderStreamEvent("pedido-2", 20L, 80.0, Instant.now()));
        stream.publish(new OrderStreamEvent("pedido-3", 10L, 50.0, Instant.now()));

        OrderBatchSummary summary = processor.processNextBatch(3);

        assertEquals(3, summary.processedEvents());
        assertEquals(250.0, summary.totalAmount());
        assertEquals(2, summary.distinctEventIds());
        assertEquals(0, processor.pendingEvents());
    }
}
