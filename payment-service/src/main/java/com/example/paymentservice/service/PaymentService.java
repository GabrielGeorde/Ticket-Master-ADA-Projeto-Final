package com.example.paymentservice.service;

import com.example.paymentservice.service.strategy.PaymentStrategy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final Map<String, PaymentStrategy> strategies;

    public PaymentService(List<PaymentStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(
                        strategy -> normalizeMethod(strategy.method()),
                        strategy -> strategy
                ));
    }

    public PaymentDecision processPayment(double amount, String method) {
        if (amount <= 0) {
            return PaymentDecision.INVALID_AMOUNT;
        }

        PaymentStrategy strategy = strategies.get(normalizeMethod(method));
        if (strategy == null) {
            return PaymentDecision.INVALID_METHOD;
        }

        return strategy.approve(amount) ? PaymentDecision.APPROVED : PaymentDecision.DECLINED;
    }

    private String normalizeMethod(String method) {
        if (method == null || method.isBlank()) {
            return "";
        }
        return method.trim().toUpperCase(Locale.ROOT);
    }

    public enum PaymentDecision {
        APPROVED,
        DECLINED,
        INVALID_AMOUNT,
        INVALID_METHOD
    }
}
