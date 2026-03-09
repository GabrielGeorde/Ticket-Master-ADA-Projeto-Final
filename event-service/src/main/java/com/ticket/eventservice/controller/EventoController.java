package com.ticket.eventservice.controller;

import com.ticket.eventservice.dto.CriarEventoRequest;
import com.ticket.eventservice.dto.OperacaoEventoResponse;
import com.ticket.eventservice.model.Evento;
import com.ticket.eventservice.service.EventoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/eventos", "/eventos/", "/events", "/events/"})
@SecurityRequirement(name = "bearerAuth")
public class EventoController {

    private final EventoService service;

    public EventoController(EventoService service) {
        this.service = service;
    }

    @GetMapping({"", "/"})
    public List<Evento> listarEventos() {
        return service.listarEventos();
    }

    @PostMapping({"", "/"})
    public ResponseEntity<Evento> criarEvento(@Valid @RequestBody CriarEventoRequest request) {
        Evento criado = service.salvarEvento(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PostMapping({"/{id}/reservar", "/{id}/reservar/"})
    public ResponseEntity<OperacaoEventoResponse> reservarIngresso(@PathVariable Long id) {
        String mensagem = service.reservarIngresso(id);
        return ResponseEntity.ok(new OperacaoEventoResponse(mensagem));
    }

    @PostMapping({"/{id}/cancelar", "/{id}/cancelar/"})
    public ResponseEntity<OperacaoEventoResponse> cancelarReserva(@PathVariable Long id) {
        String mensagem = service.cancelarReserva(id);
        return ResponseEntity.ok(new OperacaoEventoResponse(mensagem));
    }
}
