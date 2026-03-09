package com.ticket.eventservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CriarEventoRequest(
        @NotBlank(message = "nome e obrigatorio")
        String nome,

        @NotBlank(message = "local e obrigatorio")
        String local,

        @NotNull(message = "ingressosDisponiveis e obrigatorio")
        @Min(value = 1, message = "ingressosDisponiveis deve ser maior que zero")
        Integer ingressosDisponiveis
) {
}
