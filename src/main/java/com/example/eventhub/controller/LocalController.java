package com.example.eventhub.controller;

import com.example.eventhub.dto.local.LocalRequest;
import com.example.eventhub.dto.local.LocalResponse;
import com.example.eventhub.service.LocalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/locais")
@Tag(name = "Locais", description = "Gerenciamento de locais")
public class LocalController {

    private final LocalService localService;

    public LocalController(LocalService localService) {
        this.localService = localService;
    }

    @PostMapping
    @Operation(summary = "Cadastra um local")
    public ResponseEntity<LocalResponse> cadastrar(
            @RequestBody @Valid LocalRequest request
    ) {
        LocalResponse response = localService.cadastrar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Lista todos os locais")
    public List<LocalResponse> listar() {
        return localService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um local por identificador")
    public LocalResponse buscarPorId(@PathVariable("id") Long id) {
        return localService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um local")
    public LocalResponse atualizar(
            @PathVariable("id") Long id,
            @RequestBody @Valid LocalRequest request
    ) {
        return localService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um local sem eventos vinculados")
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        localService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
