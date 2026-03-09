package com.example.orderservice.controller;

import com.example.orderservice.dto.OrderBatchProcessResponse;
import com.example.orderservice.dto.OrderBatchStatusResponse;
import com.example.orderservice.service.OrderBatchProcessor;
import com.example.orderservice.service.OrderBatchSummary;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

class OrderBatchControllerTests {

    @Test
    void processBatchComSucessoDeveRetornarResumo() {
        OrderBatchProcessor processor = mock(OrderBatchProcessor.class);
        when(processor.processNextBatch(10)).thenReturn(new OrderBatchSummary(2, 180.0, 2, Instant.now()));
        when(processor.pendingEvents()).thenReturn(3);
        OrderBatchController controller = new OrderBatchController(processor);

        ResponseEntity<OrderBatchProcessResponse> response = controller.processBatch(10);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().processedEvents());
        assertEquals(180.0, response.getBody().totalAmount());
        assertEquals(3, response.getBody().pendingEvents());
    }

    @Test
    void processBatchComTamanhoInvalidoDeveRetornarBadRequest() {
        OrderBatchController controller = new OrderBatchController(mock(OrderBatchProcessor.class));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> controller.processBatch(0)
        );

        assertEquals(BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void statusDeveRetornarUltimoLoteQuandoExistente() {
        OrderBatchProcessor processor = mock(OrderBatchProcessor.class);
        when(processor.pendingEvents()).thenReturn(1);
        when(processor.processedBatches()).thenReturn(4);
        when(processor.lastBatch()).thenReturn(Optional.of(new OrderBatchSummary(5, 300.0, 3, Instant.now())));
        OrderBatchController controller = new OrderBatchController(processor);

        ResponseEntity<OrderBatchStatusResponse> response = controller.getStatus();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(4, response.getBody().processedBatches());
        assertEquals(5, response.getBody().lastBatchEvents());
        assertEquals(300.0, response.getBody().lastBatchTotalAmount());
    }
}
