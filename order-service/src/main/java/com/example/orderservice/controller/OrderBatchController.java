package com.example.orderservice.controller;

import com.example.orderservice.dto.OrderBatchProcessResponse;
import com.example.orderservice.dto.OrderBatchStatusResponse;
import com.example.orderservice.service.OrderBatchProcessor;
import com.example.orderservice.service.OrderBatchSummary;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@RequestMapping("/orders/batch")
@SecurityRequirement(name = "bearerAuth")
public class OrderBatchController {

    private final OrderBatchProcessor batchProcessor;

    public OrderBatchController(OrderBatchProcessor batchProcessor) {
        this.batchProcessor = batchProcessor;
    }

    @PostMapping("/process")
    public ResponseEntity<OrderBatchProcessResponse> processBatch(
            @RequestParam(defaultValue = "50") int maxItems) {
        if (maxItems <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "maxItems deve ser maior que zero");
        }

        OrderBatchSummary summary = batchProcessor.processNextBatch(maxItems);
        return ResponseEntity.ok(new OrderBatchProcessResponse(
                summary.processedEvents(),
                summary.totalAmount(),
                summary.distinctEventIds(),
                batchProcessor.pendingEvents()
        ));
    }

    @GetMapping("/status")
    public ResponseEntity<OrderBatchStatusResponse> getStatus() {
        Optional<OrderBatchSummary> lastBatch = batchProcessor.lastBatch();
        return ResponseEntity.ok(new OrderBatchStatusResponse(
                batchProcessor.pendingEvents(),
                batchProcessor.processedBatches(),
                lastBatch.map(OrderBatchSummary::processedEvents).orElse(0),
                lastBatch.map(OrderBatchSummary::totalAmount).orElse(0.0),
                lastBatch.map(OrderBatchSummary::distinctEventIds).orElse(0L)
        ));
    }
}
