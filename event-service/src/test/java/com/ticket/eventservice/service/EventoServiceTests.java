package com.ticket.eventservice.service;

import com.ticket.eventservice.model.Evento;
import com.ticket.eventservice.repository.EventoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.http.HttpStatus.CONFLICT;

@SpringBootTest
class EventoServiceTests {

    @Autowired
    private EventoService eventoService;

    @Autowired
    private EventoRepository eventoRepository;

    @BeforeEach
    void setup() {
        eventoRepository.deleteAll();
    }

    @Test
    void reservarIngressoDeveDiminuirQuantidadeDisponivel() {
        Evento evento = eventoRepository.save(new Evento("Show", "Sao Paulo", 10, 10));

        eventoService.reservarIngresso(evento.getId());

        Evento atualizado = eventoRepository.findById(evento.getId()).orElseThrow();
        assertEquals(9, atualizado.getIngressosDisponiveis());
    }

    @Test
    void cancelarReservaSemIngressoReservadoDeveRetornarConflito() {
        Evento evento = eventoRepository.save(new Evento("Show", "Sao Paulo", 10, 10));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> eventoService.cancelarReserva(evento.getId())
        );

        assertEquals(CONFLICT, ex.getStatusCode());
    }
}
