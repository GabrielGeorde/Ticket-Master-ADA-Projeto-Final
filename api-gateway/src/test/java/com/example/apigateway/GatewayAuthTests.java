package com.example.apigateway;

import com.example.apigateway.gateway.GatewayApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@SpringBootTest(classes = GatewayApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayAuthTests {

    @LocalServerPort
    private int port;

    @Test
    void loginValidoDeveRetornarTokenJwt() {
        String body = client().post()
                .uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"username":"admin","password":"admin123"}
                        """)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        org.junit.jupiter.api.Assertions.assertNotNull(body);
        org.junit.jupiter.api.Assertions.assertTrue(body.contains("access_token"));
        org.junit.jupiter.api.Assertions.assertTrue(body.contains("Bearer"));
    }

    @Test
    void loginInvalidoDeveRetornarUnauthorized() {
        Integer status = client().post()
                .uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"username":"admin","password":"senha-errada"}
                        """)
                .exchangeToMono(response -> Mono.just(response.statusCode().value()))
                .block();

        org.junit.jupiter.api.Assertions.assertEquals(401, status);
    }

    @Test
    void rotaPrivadaSemTokenDeveRetornarUnauthorized() {
        Integer status = client().get()
                .uri("/orders/ping")
                .exchangeToMono(response -> Mono.just(response.statusCode().value()))
                .block();

        org.junit.jupiter.api.Assertions.assertEquals(401, status);
    }

    @Test
    void indexSemTokenDeveRetornarOk() {
        Integer status = client().get()
                .uri("/")
                .exchangeToMono(response -> Mono.just(response.statusCode().value()))
                .block();

        org.junit.jupiter.api.Assertions.assertEquals(200, status);
    }

    private WebClient client() {
        return WebClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }
}
