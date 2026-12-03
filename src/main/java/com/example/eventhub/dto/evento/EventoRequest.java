package com.example.eventhub.dto.evento;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventoRequest(
        @NotBlank(message = "O nome do evento e obrigatorio")
        @Size(max = 150, message = "O nome deve ter no maximo 150 caracteres")
        String nome,

        @Size(max = 1000, message = "A descricao deve ter no maximo 1000 caracteres")
        String descricao,

        @NotNull(message = "A data e obrigatoria")
        @FutureOrPresent(message = "A data do evento nao pode ser no passado")
        LocalDate data,

        @NotNull(message = "O horario e obrigatorio")
        LocalTime horario,

        @NotNull(message = "O limite de participantes e obrigatorio")
        @Positive(message = "O limite de participantes deve ser maior que zero")
        Integer limiteParticipantes,

        @NotNull(message = "A categoria e obrigatoria")
        @Positive(message = "O identificador da categoria deve ser positivo")
        Long categoriaId,

        @NotNull(message = "O local e obrigatorio")
        @Positive(message = "O identificador do local deve ser positivo")
        Long localId
) {
}
