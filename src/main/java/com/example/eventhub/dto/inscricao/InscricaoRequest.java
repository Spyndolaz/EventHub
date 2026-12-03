package com.example.eventhub.dto.inscricao;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record InscricaoRequest(
        @NotNull(message = "O participante e obrigatorio")
        @Positive(message = "O identificador do participante deve ser positivo")
        Long participanteId,

        @NotNull(message = "O evento e obrigatorio")
        @Positive(message = "O identificador do evento deve ser positivo")
        Long eventoId
) {
}
