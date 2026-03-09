package com.example.orderservice.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SimpleCircuitBreakerTests {

    @Test
    void deveAbrirCircuitoAposLimiteDeFalhasTecnicas() {
        SimpleCircuitBreaker circuitBreaker = new SimpleCircuitBreaker("payment-service", 2, 10_000);

        assertThrows(RuntimeException.class, () -> circuitBreaker.execute(
                () -> {
                    throw new RuntimeException("falha 1");
                },
                ex -> true
        ));

        assertThrows(RuntimeException.class, () -> circuitBreaker.execute(
                () -> {
                    throw new RuntimeException("falha 2");
                },
                ex -> true
        ));

        assertThrows(CircuitOpenException.class, () -> circuitBreaker.execute(
                () -> "ok",
                ex -> true
        ));
    }

    @Test
    void naoDeveAbrirCircuitoParaFalhasDeNegocioNaoContabilizadas() {
        SimpleCircuitBreaker circuitBreaker = new SimpleCircuitBreaker("event-service", 2, 10_000);

        assertThrows(IllegalArgumentException.class, () -> circuitBreaker.execute(
                () -> {
                    throw new IllegalArgumentException("falha de negocio");
                },
                ex -> !(ex instanceof IllegalArgumentException)
        ));

        String resultado = circuitBreaker.execute(
                () -> "ok",
                ex -> true
        );

        assertEquals("ok", resultado);
    }
}
