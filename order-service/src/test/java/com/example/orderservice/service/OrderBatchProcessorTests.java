package com.example.orderservice.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderBatchProcessorTests {

    @Test
    void processaLoteComAgregacaoDeStream() {
        OrderEventStream stream = new OrderEventStream();
        OrderBatchProcessor processor = new OrderBatchProcessor(stream);

        stream.publish(new OrderStreamEvent("o-1", 1L, 100.0, Instant.now()));
        stream.publish(new OrderStreamEvent("o-2", 1L, 50.0, Instant.now()));
        stream.publish(new OrderStreamEvent("o-3", 2L, 30.0, Instant.now()));

        OrderBatchSummary summary = processor.processNextBatch(2);

        assertEquals(2, summary.processedEvents());
        assertEquals(150.0, summary.totalAmount());
        assertEquals(1, summary.distinctEventIds());
        assertEquals(1, processor.pendingEvents());
        assertEquals(1, processor.processedBatches());
    }

    @Test
    void processarLoteVazioRetornaResumoSemItens() {
        OrderBatchProcessor processor = new OrderBatchProcessor(new OrderEventStream());

        OrderBatchSummary summary = processor.processNextBatch(10);

        assertEquals(0, summary.processedEvents());
        assertEquals(0.0, summary.totalAmount());
        assertEquals(0, summary.distinctEventIds());
        assertEquals(0, processor.processedBatches());
    }

    @Test
    void processarComTamanhoInvalidoDeveLancarExcecao() {
        OrderBatchProcessor processor = new OrderBatchProcessor(new OrderEventStream());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> processor.processNextBatch(0)
        );

        assertEquals("Tamanho do lote deve ser maior que zero", ex.getMessage());
    }
}
