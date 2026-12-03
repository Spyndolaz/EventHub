package com.example.eventhub.controller;

import com.example.eventhub.dto.evento.EventoRequest;
import com.example.eventhub.dto.evento.EventoResponse;
import com.example.eventhub.service.EventoService;
import com.example.eventhub.status.StatusEvento;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/eventos")
@Tag(name = "Eventos", description = "Gerenciamento de eventos")
public class EventoController {

    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @PostMapping
    @Operation(summary = "Cadastra um evento")
    public ResponseEntity<EventoResponse> cadastrar(@RequestBody @Valid EventoRequest request) {
        EventoResponse response = eventoService.cadastrar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Lista eventos, permitindo filtros opcionais")
    public List<EventoResponse> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long localId,
            @RequestParam(required = false) StatusEvento status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    ) {
        if (nome != null && !nome.isBlank()) {
            return eventoService.buscarPorNome(nome);
        }
        if (categoriaId != null) {
            return eventoService.buscarPorCategoria(categoriaId);
        }
        if (localId != null) {
            return eventoService.buscarPorLocal(localId);
        }
        if (status != null) {
            return eventoService.buscarPorStatus(status);
        }
        if (data != null) {
            return eventoService.buscarPorData(data);
        }
        return eventoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um evento por identificador")
    public EventoResponse buscarPorId(@PathVariable("id") Long id) {
        return eventoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um evento")
    public EventoResponse atualizar(
            @PathVariable("id") Long id,
            @RequestBody @Valid EventoRequest request
    ) {
        return eventoService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um evento sem inscricoes")
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        eventoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/fechar")
    @Operation(summary = "Fecha um evento manualmente")
    public EventoResponse fechar(@PathVariable("id") Long id) {
        return eventoService.fechar(id);
    }

    @PatchMapping("/{id}/reabrir")
    @Operation(summary = "Reabre um evento fechado")
    public EventoResponse reabrir(@PathVariable("id") Long id) {
        return eventoService.reabrir(id);
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancela um evento")
    public EventoResponse cancelar(@PathVariable("id") Long id) {
        return eventoService.cancelar(id);
    }
}
