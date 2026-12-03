package com.example.eventhub.dto.inscricao;

import com.example.eventhub.dto.evento.EventoResumoResponse;
import com.example.eventhub.dto.participante.ParticipanteResumoResponse;
import com.example.eventhub.status.StatusInscricao;

import java.time.LocalDate;

public record InscricaoResponse(
        Long id,
        LocalDate dataInscricao,
        StatusInscricao status,
        ParticipanteResumoResponse participante,
        EventoResumoResponse evento
) {
}
