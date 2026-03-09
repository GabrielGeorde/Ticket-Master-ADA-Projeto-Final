package com.example.paymentservice.service.strategy;

import org.springframework.stereotype.Component;

@Component
public class PixPaymentStrategy implements PaymentStrategy {

    @Override
    public String method() {
        return "PIX";
    }

    @Override
    public boolean approve(double amount) {
        return amount <= 5000;
    }
}
