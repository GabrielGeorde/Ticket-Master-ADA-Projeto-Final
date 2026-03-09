package com.example.orderservice.service;

import java.time.Instant;

public record OrderStreamEvent(
        String orderId,
        Long eventId,
        double amount,
        Instant createdAt
) {
}
