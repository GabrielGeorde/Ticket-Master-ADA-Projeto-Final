package com.example.paymentservice.service.strategy;

import org.springframework.stereotype.Component;

@Component
public class CreditCardPaymentStrategy implements PaymentStrategy {

    @Override
    public String method() {
        return "CREDIT_CARD";
    }

    @Override
    public boolean approve(double amount) {
        return amount <= 10000;
    }
}
