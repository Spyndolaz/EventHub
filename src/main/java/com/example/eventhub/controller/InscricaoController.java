package com.example.eventhub.controller;

import com.example.eventhub.dto.inscricao.InscricaoRequest;
import com.example.eventhub.dto.inscricao.InscricaoResponse;
import com.example.eventhub.service.InscricaoService;
import com.example.eventhub.status.StatusInscricao;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/inscricoes")
@Tag(name = "Inscricoes", description = "Gerenciamento de inscricoes em eventos")
public class InscricaoController {

    private final InscricaoService inscricaoService;

    public InscricaoController(InscricaoService inscricaoService) {
        this.inscricaoService = inscricaoService;
    }

    @PostMapping
    @Operation(summary = "Realiza a inscricao de um participante em um evento")
    public ResponseEntity<InscricaoResponse> cadastrar(
            @RequestBody @Valid InscricaoRequest request
    ) {
        InscricaoResponse response = inscricaoService.cadastrar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Lista inscricoes, permitindo filtros opcionais")
    public List<InscricaoResponse> listar(
            @RequestParam(required = false) Long eventoId,
            @RequestParam(required = false) Long participanteId,
            @RequestParam(required = false) StatusInscricao status
    ) {
        if (eventoId != null) {
            return inscricaoService.listarPorEvento(eventoId);
        }
        if (participanteId != null) {
            return inscricaoService.listarPorParticipante(participanteId);
        }
        if (status != null) {
            return inscricaoService.listarPorStatus(status);
        }
        return inscricaoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma inscricao por identificador")
    public InscricaoResponse buscarPorId(@PathVariable("id") Long id) {
        return inscricaoService.buscarPorId(id);
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancela uma inscricao e libera a vaga")
    public InscricaoResponse cancelar(@PathVariable("id") Long id) {
        return inscricaoService.cancelarInscricao(id);
    }
}
