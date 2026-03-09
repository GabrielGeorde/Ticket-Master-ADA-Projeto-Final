package com.example.orderservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(value = "order.batch.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class OrderBatchScheduler {

    private static final Logger logger = LoggerFactory.getLogger(OrderBatchScheduler.class);

    private final OrderBatchProcessor batchProcessor;
    private final int maxItemsPerBatch;

    public OrderBatchScheduler(
            OrderBatchProcessor batchProcessor,
            @Value("${order.batch.max-size:50}") int maxItemsPerBatch) {
        this.batchProcessor = batchProcessor;
        this.maxItemsPerBatch = Math.max(1, maxItemsPerBatch);
    }

    @Scheduled(fixedDelayString = "${order.batch.fixed-delay-ms:30000}")
    public void processScheduledBatch() {
        OrderBatchSummary summary = batchProcessor.processNextBatch(maxItemsPerBatch);
        if (summary.processedEvents() > 0) {
            logger.info(
                    "Batch processado: eventos={}, total={}, eventosDistintos={}",
                    summary.processedEvents(),
                    summary.totalAmount(),
                    summary.distinctEventIds()
            );
        }
    }
}
