package com.example.paymentservice.controller;

import com.example.paymentservice.dto.PaymentResponse;
import com.example.paymentservice.service.PaymentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/pay")
    public ResponseEntity<PaymentResponse> pay(
            @RequestParam double amount,
            @RequestParam(defaultValue = "PIX") String method) {
        PaymentService.PaymentDecision decision = paymentService.processPayment(amount, method);

        if (decision == PaymentService.PaymentDecision.INVALID_AMOUNT) {
            return ResponseEntity.badRequest()
                    .body(new PaymentResponse("INVALID_AMOUNT", "Valor invalido para pagamento"));
        }

        if (decision == PaymentService.PaymentDecision.INVALID_METHOD) {
            return ResponseEntity.badRequest()
                    .body(new PaymentResponse("INVALID_METHOD", "Metodo de pagamento invalido"));
        }

        if (decision == PaymentService.PaymentDecision.APPROVED) {
            return ResponseEntity.ok(new PaymentResponse("APPROVED", "Pagamento aprovado via " + method.toUpperCase()));
        }

        return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                .body(new PaymentResponse("DECLINED", "Pagamento recusado para o metodo " + method.toUpperCase()));
    }
}
