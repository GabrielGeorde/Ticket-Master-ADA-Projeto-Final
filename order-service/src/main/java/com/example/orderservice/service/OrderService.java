package com.example.orderservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.util.UUID;

@Service
public class OrderService {

    private static final String RESERVE_PATH = "/eventos/%d/reservar";
    private static final String CANCEL_PATH = "/eventos/%d/cancelar";
    private static final String PAYMENT_PATH = "/payments/pay";
    private static final int CONNECT_TIMEOUT_MS = 3000;
    private static final int READ_TIMEOUT_MS = 5000;
    private static final int CIRCUIT_FAILURE_THRESHOLD = 3;
    private static final long CIRCUIT_OPEN_INTERVAL_MS = 15000;

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final RestTemplate restTemplate;
    private final String eventServiceUrl;
    private final String paymentServiceUrl;
    private final SimpleCircuitBreaker eventCircuitBreaker;
    private final SimpleCircuitBreaker paymentCircuitBreaker;
    private final OrderEventStream orderEventStream;

    public OrderService(
            @Value("${event.service.url}") String eventServiceUrl,
            @Value("${payment.service.url}") String paymentServiceUrl,
            OrderEventStream orderEventStream) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(CONNECT_TIMEOUT_MS);
        requestFactory.setReadTimeout(READ_TIMEOUT_MS);

        this.restTemplate = new RestTemplate(requestFactory);
        this.eventServiceUrl = normalizeBaseUrl(eventServiceUrl);
        this.paymentServiceUrl = normalizeBaseUrl(paymentServiceUrl);
        this.orderEventStream = orderEventStream;
        this.eventCircuitBreaker = new SimpleCircuitBreaker(
                "event-service",
                CIRCUIT_FAILURE_THRESHOLD,
                CIRCUIT_OPEN_INTERVAL_MS
        );
        this.paymentCircuitBreaker = new SimpleCircuitBreaker(
                "payment-service",
                CIRCUIT_FAILURE_THRESHOLD,
                CIRCUIT_OPEN_INTERVAL_MS
        );
    }

    public String createOrder(Long eventId, double amount) {
        if (amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valor invalido para pagamento");
        }

        try {
            eventCircuitBreaker.execute(
                    () -> restTemplate.postForEntity(
                            eventServiceUrl + String.format(RESERVE_PATH, eventId),
                            null,
                            Void.class
                    ),
                    ex -> !(ex instanceof HttpClientErrorException)
            );
        } catch (CircuitOpenException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Event-service temporariamente indisponivel (circuit breaker aberto)",
                    ex
            );
        } catch (HttpClientErrorException ex) {
            if (HttpStatus.NOT_FOUND.equals(ex.getStatusCode())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento nao encontrado", ex);
            }
            if (HttpStatus.CONFLICT.equals(ex.getStatusCode())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Sem ingressos disponiveis", ex);
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Falha ao reservar ingresso", ex);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Falha ao reservar ingresso", ex);
        }

        try {
            paymentCircuitBreaker.execute(
                    () -> restTemplate.postForEntity(
                            UriComponentsBuilder.fromUriString(paymentServiceUrl)
                                    .path(PAYMENT_PATH)
                                    .queryParam("amount", amount)
                                    .build()
                                    .toUriString(),
                            null,
                            Void.class
                    ),
                    ex -> !(ex instanceof HttpClientErrorException)
            );
        } catch (CircuitOpenException ex) {
            compensarReserva(eventId);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Payment-service temporariamente indisponivel (circuit breaker aberto), reserva cancelada",
                    ex
            );
        } catch (HttpClientErrorException ex) {
            compensarReserva(eventId);
            if (HttpStatus.BAD_REQUEST.equals(ex.getStatusCode())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valor invalido para pagamento", ex);
            }
            if (HttpStatus.PAYMENT_REQUIRED.equals(ex.getStatusCode())) {
                throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "Pagamento recusado, reserva cancelada", ex);
            }
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Falha na comunicacao com pagamento, reserva cancelada",
                    ex
            );
        } catch (RestClientException ex) {
            compensarReserva(eventId);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Falha na comunicacao com pagamento, reserva cancelada",
                    ex
            );
        }

        orderEventStream.publish(new OrderStreamEvent(
                UUID.randomUUID().toString(),
                eventId,
                amount,
                Instant.now()
        ));

        return "Pedido concluido";
    }

    private void compensarReserva(Long eventId) {
        try {
            restTemplate.postForEntity(
                    eventServiceUrl + String.format(CANCEL_PATH, eventId),
                    null,
                    Void.class
            );
        } catch (RestClientException ex) {
            logger.error("Falha ao compensar reserva do evento {}", eventId, ex);
        }
    }

    private String normalizeBaseUrl(String rawUrl) {
        if (rawUrl.endsWith("/")) {
            return rawUrl.substring(0, rawUrl.length() - 1);
        }
        return rawUrl;
    }
}
