package com.example.eventhub.dto.participante;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ParticipanteRequest(
        @NotBlank(message = "O nome e obrigatorio")
        @Size(max = 150, message = "O nome deve ter no maximo 150 caracteres")
        String nome,

        @NotBlank(message = "O CPF e obrigatorio")
        @Pattern(
                regexp = "^\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}$",
                message = "O CPF deve conter 11 digitos"
        )
        String cpf,

        @NotBlank(message = "O e-mail e obrigatorio")
        @Email(message = "O e-mail deve ser valido")
        @Size(max = 150, message = "O e-mail deve ter no maximo 150 caracteres")
        String email,

        @NotBlank(message = "O telefone e obrigatorio")
        @Pattern(
                regexp = "^\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}$",
                message = "O telefone deve conter DDD e 8 ou 9 digitos"
        )
        String telefone
) {
}
