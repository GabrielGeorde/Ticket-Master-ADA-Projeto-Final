package com.ticket.eventservice.service;

import com.ticket.eventservice.dto.CriarEventoRequest;
import com.ticket.eventservice.model.Evento;
import com.ticket.eventservice.repository.EventoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import java.util.List;

@Service
public class EventoService {

    private final EventoRepository repository;

    public EventoService(EventoRepository repository) {
        this.repository = repository;
    }

    public List<Evento> listarEventos() {
        return repository.findAll();
    }

    public Evento salvarEvento(CriarEventoRequest request) {
        int ingressosDisponiveis = request.ingressosDisponiveis();
        if (ingressosDisponiveis <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "Quantidade de ingressos invalida");
        }

        Evento evento = new Evento(
                request.nome().trim(),
                request.local().trim(),
                ingressosDisponiveis,
                ingressosDisponiveis
        );
        return repository.save(evento);
    }

    @Transactional
    public String reservarIngresso(Long id) {
        Evento evento = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Evento nao encontrado"));

        if (evento.getIngressosDisponiveis() <= 0) {
            throw new ResponseStatusException(CONFLICT, "Sem ingressos disponiveis");
        }

        evento.setIngressosDisponiveis(evento.getIngressosDisponiveis() - 1);
        repository.save(evento);
        return "evento reservado";
    }

    @Transactional
    public String cancelarReserva(Long id) {
        Evento evento = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Evento nao encontrado"));

        if (evento.getIngressosDisponiveis() >= evento.getCapacidadeMaxima()) {
            throw new ResponseStatusException(CONFLICT, "Nao existem reservas para cancelar");
        }

        evento.setIngressosDisponiveis(evento.getIngressosDisponiveis() + 1);
        repository.save(evento);
        return "evento cancelado";
    }
}
