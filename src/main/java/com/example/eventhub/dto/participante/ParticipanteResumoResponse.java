package com.example.eventhub.dto.participante;

public record ParticipanteResumoResponse(
        Long id,
        String nome,
        String cpf,
        String email
) {
}
