package com.example.paymentservice.service.strategy;

import org.springframework.stereotype.Component;

@Component
public class DebitCardPaymentStrategy implements PaymentStrategy {

    @Override
    public String method() {
        return "DEBIT_CARD";
    }

    @Override
    public boolean approve(double amount) {
        return amount <= 8000;
    }
}
