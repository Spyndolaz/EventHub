package com.example.eventhub.dto.local;

public record LocalResumoResponse(
        Long id,
        String nome,
        String cidade,
        String endereco,
        Integer capacidadeMaxima
) {
}
