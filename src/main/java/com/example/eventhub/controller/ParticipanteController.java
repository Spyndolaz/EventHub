package com.example.eventhub.controller;

import com.example.eventhub.dto.participante.ParticipanteRequest;
import com.example.eventhub.dto.participante.ParticipanteResponse;
import com.example.eventhub.service.ParticipanteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/participantes")
@Tag(name = "Participantes", description = "Gerenciamento de participantes")
public class ParticipanteController {

    private final ParticipanteService participanteService;

    public ParticipanteController(ParticipanteService participanteService) {
        this.participanteService = participanteService;
    }

    @PostMapping
    @Operation(summary = "Cadastra um participante")
    public ResponseEntity<ParticipanteResponse> cadastrar(
            @RequestBody @Valid ParticipanteRequest request
    ) {
        ParticipanteResponse response = participanteService.cadastrar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Lista participantes, permitindo busca por nome, CPF ou e-mail")
    public List<ParticipanteResponse> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String cpf,
            @RequestParam(required = false) String email
    ) {
        if (nome != null && !nome.isBlank()) {
            return participanteService.buscarPorNomeParticipante(nome);
        }
        if (cpf != null && !cpf.isBlank()) {
            return participanteService.buscarPorCpf(cpf);
        }
        if (email != null && !email.isBlank()) {
            return participanteService.buscarPorEmail(email);
        }
        return participanteService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um participante por identificador")
    public ParticipanteResponse buscarPorId(@PathVariable("id") Long id) {
        return participanteService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um participante")
    public ParticipanteResponse atualizar(
            @PathVariable("id") Long id,
            @RequestBody @Valid ParticipanteRequest request
    ) {
        return participanteService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um participante sem inscricoes")
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        participanteService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
