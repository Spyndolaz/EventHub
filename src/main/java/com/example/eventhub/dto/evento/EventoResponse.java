package com.example.eventhub.dto.evento;

import com.example.eventhub.dto.categoria.CategoriaResumoResponse;
import com.example.eventhub.dto.local.LocalResumoResponse;
import com.example.eventhub.status.MotivoFechamento;
import com.example.eventhub.status.StatusEvento;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventoResponse(
        Long id,
        String nome,
        String descricao,
        LocalDate data,
        LocalTime horario,
        StatusEvento status,
        MotivoFechamento motivoFechamento,
        CategoriaResumoResponse categoria,
        LocalResumoResponse local,
        Integer limiteParticipantes,
        long inscricoesAtivas,
        long vagasRestantes
) {
}
