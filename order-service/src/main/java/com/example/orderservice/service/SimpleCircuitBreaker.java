package com.example.orderservice.service;

import java.util.function.Predicate;

public class SimpleCircuitBreaker {

    private final String name;
    private final int failureThreshold;
    private final long openIntervalMillis;

    private int failureCount;
    private long openUntilEpochMillis;

    public SimpleCircuitBreaker(String name, int failureThreshold, long openIntervalMillis) {
        this.name = name;
        this.failureThreshold = failureThreshold;
        this.openIntervalMillis = openIntervalMillis;
    }

    public synchronized <T> T execute(CircuitAction<T> action, Predicate<RuntimeException> shouldRecordFailure) {
        if (isOpen()) {
            throw new CircuitOpenException(name);
        }

        try {
            T result = action.run();
            onSuccess();
            return result;
        } catch (RuntimeException ex) {
            if (shouldRecordFailure.test(ex)) {
                onFailure();
            }
            throw ex;
        }
    }

    private boolean isOpen() {
        long now = System.currentTimeMillis();
        return now < openUntilEpochMillis;
    }

    private void onSuccess() {
        failureCount = 0;
        openUntilEpochMillis = 0;
    }

    private void onFailure() {
        failureCount++;
        if (failureCount >= failureThreshold) {
            openUntilEpochMillis = System.currentTimeMillis() + openIntervalMillis;
            failureCount = 0;
        }
    }

    @FunctionalInterface
    public interface CircuitAction<T> {
        T run();
    }
}
