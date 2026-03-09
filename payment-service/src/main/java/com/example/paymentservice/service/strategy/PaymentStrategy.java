package com.example.paymentservice.service.strategy;

public interface PaymentStrategy {

    String method();

    boolean approve(double amount);
}
