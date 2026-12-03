package com.example.eventhub.dto.dashboard;

public record InscricoesPorMesResponse(
        Integer ano,
        Integer mes,
        Long totalInscricoes,
        Long inscricoesAtivas
) {
}
