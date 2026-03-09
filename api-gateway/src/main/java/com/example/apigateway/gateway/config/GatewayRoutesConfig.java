package com.example.apigateway.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator eventMasterRoutes(
            RouteLocatorBuilder builder,
            @Value("${eventmaster.routes.event-service-uri:http://localhost:8081}") String eventServiceUri,
            @Value("${eventmaster.routes.order-service-uri:http://localhost:8082}") String orderServiceUri,
            @Value("${eventmaster.routes.payment-service-uri:http://localhost:8083}") String paymentServiceUri) {

        return builder.routes()
                .route("event-service", r -> r
                        .path("/events/**", "/eventos/**")
                        .uri(eventServiceUri))
                .route("order-service", r -> r
                        .path("/orders/**")
                        .uri(orderServiceUri))
                .route("payment-service", r -> r
                        .path("/payments/**")
                        .uri(paymentServiceUri))
                .build();
    }
}
