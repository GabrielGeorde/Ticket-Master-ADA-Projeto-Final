package com.example.orderservice.service;

public class CircuitOpenException extends RuntimeException {

    public CircuitOpenException(String serviceName) {
        super("Circuit breaker aberto para " + serviceName);
    }
}
