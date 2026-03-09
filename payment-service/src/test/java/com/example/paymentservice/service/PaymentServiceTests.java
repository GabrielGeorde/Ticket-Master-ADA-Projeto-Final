package com.example.paymentservice.service;

import com.example.paymentservice.service.strategy.CreditCardPaymentStrategy;
import com.example.paymentservice.service.strategy.DebitCardPaymentStrategy;
import com.example.paymentservice.service.strategy.PixPaymentStrategy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentServiceTests {

    private final PaymentService paymentService = new PaymentService(List.of(
            new PixPaymentStrategy(),
            new DebitCardPaymentStrategy(),
            new CreditCardPaymentStrategy()
    ));

    @Test
    void deveAprovarPixAteLimite() {
        PaymentService.PaymentDecision decision = paymentService.processPayment(5000, "PIX");

        assertEquals(PaymentService.PaymentDecision.APPROVED, decision);
    }

    @Test
    void deveRecusarPixAcimaDoLimite() {
        PaymentService.PaymentDecision decision = paymentService.processPayment(5001, "PIX");

        assertEquals(PaymentService.PaymentDecision.DECLINED, decision);
    }

    @Test
    void deveRetornarMetodoInvalidoQuandoMetodoNaoExiste() {
        PaymentService.PaymentDecision decision = paymentService.processPayment(100, "CRYPTO");

        assertEquals(PaymentService.PaymentDecision.INVALID_METHOD, decision);
    }
}
