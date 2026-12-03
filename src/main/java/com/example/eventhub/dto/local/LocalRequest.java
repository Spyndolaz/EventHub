package com.example.eventhub.dto.local;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record LocalRequest(
        @NotBlank(message = "O nome do local e obrigatorio")
        @Size(max = 150, message = "O nome deve ter no maximo 150 caracteres")
        String nome,

        @NotBlank(message = "A cidade e obrigatoria")
        @Size(max = 100, message = "A cidade deve ter no maximo 100 caracteres")
        String cidade,

        @NotBlank(message = "O endereco e obrigatorio")
        @Size(max = 255, message = "O endereco deve ter no maximo 255 caracteres")
        String endereco,

        @NotNull(message = "A capacidade maxima e obrigatoria")
        @Positive(message = "A capacidade maxima deve ser maior que zero")
        Integer capacidadeMaxima
) {
}
