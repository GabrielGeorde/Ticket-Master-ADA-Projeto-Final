package com.example.orderservice.behavior;

import com.example.orderservice.controller.OrderController;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

class OrderCreationBehaviorTests {

    @Test
    void givenEventoComIngressoEValorValido_whenClienteCriaPedido_thenRetorna201EPedidoConcluido() {
        OrderService orderService = mock(OrderService.class);
        when(orderService.createOrder(10L, 150.0)).thenReturn("Pedido concluido");
        OrderController controller = new OrderController(orderService);

        ResponseEntity<OrderResponse> response = controller.createOrder(10L, 150.0);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Pedido concluido", response.getBody().mensagem());
    }

    @Test
    void givenValorDePagamentoInvalido_whenClienteCriaPedido_thenRetorna400() {
        OrderService orderService = mock(OrderService.class);
        when(orderService.createOrder(10L, -1.0))
                .thenThrow(new ResponseStatusException(BAD_REQUEST, "Valor invalido para pagamento"));
        OrderController controller = new OrderController(orderService);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> controller.createOrder(10L, -1.0)
        );

        assertEquals(BAD_REQUEST, ex.getStatusCode());
    }
}
