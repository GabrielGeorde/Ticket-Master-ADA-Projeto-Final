package com.example.paymentservice.controller;

import com.example.paymentservice.dto.PaymentResponse;
import com.example.paymentservice.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PaymentControllerTests {

    @Test
    void valorInvalidoDeveRetornarBadRequest() {
        PaymentService paymentService = mock(PaymentService.class);
        when(paymentService.processPayment(-1, "PIX"))
                .thenReturn(PaymentService.PaymentDecision.INVALID_AMOUNT);
        PaymentController controller = new PaymentController(paymentService);

        ResponseEntity<PaymentResponse> response = controller.pay(-1, "PIX");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void pagamentoRecusadoDeveRetornarPaymentRequired() {
        PaymentService paymentService = mock(PaymentService.class);
        when(paymentService.processPayment(20000, "CREDIT_CARD"))
                .thenReturn(PaymentService.PaymentDecision.DECLINED);
        PaymentController controller = new PaymentController(paymentService);

        ResponseEntity<PaymentResponse> response = controller.pay(20000, "CREDIT_CARD");

        assertEquals(HttpStatus.PAYMENT_REQUIRED, response.getStatusCode());
    }

    @Test
    void pagamentoAprovadoDeveRetornarOk() {
        PaymentService paymentService = mock(PaymentService.class);
        when(paymentService.processPayment(100, "PIX"))
                .thenReturn(PaymentService.PaymentDecision.APPROVED);
        PaymentController controller = new PaymentController(paymentService);

        ResponseEntity<PaymentResponse> response = controller.pay(100, "PIX");

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void metodoInvalidoDeveRetornarBadRequest() {
        PaymentService paymentService = mock(PaymentService.class);
        when(paymentService.processPayment(100, "CRYPTO"))
                .thenReturn(PaymentService.PaymentDecision.INVALID_METHOD);
        PaymentController controller = new PaymentController(paymentService);

        ResponseEntity<PaymentResponse> response = controller.pay(100, "CRYPTO");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
