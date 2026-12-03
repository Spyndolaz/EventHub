package com.example.eventhub.dto.evento;

import com.example.eventhub.status.StatusEvento;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventoResumoResponse(
        Long id,
        String nome,
        LocalDate data,
        LocalTime horario,
        StatusEvento status
) {
}
