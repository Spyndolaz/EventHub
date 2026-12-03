package com.example.eventhub.validation;

import com.example.eventhub.dto.categoria.CategoriaRequest;
import com.example.eventhub.dto.evento.EventoRequest;
import com.example.eventhub.dto.inscricao.InscricaoRequest;
import com.example.eventhub.dto.local.LocalRequest;
import com.example.eventhub.dto.participante.ParticipanteRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DtoValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void deveAceitarEventoValido() {
        assertThat(validator.validate(eventoValido())).isEmpty();
    }

    @Test
    void deveRejeitarEventoComCamposObrigatoriosAusentes() {
        EventoRequest request = new EventoRequest(
                " ",
                null,
                null,
                null,
                -1,
                null,
                null
        );

        Set<ConstraintViolation<EventoRequest>> violations = validator.validate(request);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("nome", "data", "horario", "limiteParticipantes", "categoriaId", "localId");
    }

    @Test
    void deveRejeitarDataNoPassado() {
        EventoRequest request = new EventoRequest(
                "Evento",
                null,
                LocalDate.now().minusDays(1),
                LocalTime.of(19, 0),
                10,
                1L,
                1L
        );

        assertThat(validator.validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("data");
    }

    @Test
    void deveRejeitarParticipanteComCpfEmailETelefoneInvalidos() {
        ParticipanteRequest request = new ParticipanteRequest(
                "Ana",
                "123",
                "email-invalido",
                "123"
        );

        assertThat(validator.validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("cpf", "email", "telefone");
    }

    @Test
    void deveAceitarParticipanteValido() {
        ParticipanteRequest request = new ParticipanteRequest(
                "Ana Souza",
                "123.456.789-01",
                "ana@example.com",
                "(47) 99999-0000"
        );

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void deveRejeitarCategoriaSemNome() {
        assertThat(validator.validate(new CategoriaRequest(" ", null)))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("nome");
    }

    @Test
    void deveRejeitarLocalComCapacidadeNaoPositiva() {
        LocalRequest request = new LocalRequest("Local", "Cidade", "Endereco", 0);

        assertThat(validator.validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("capacidadeMaxima");
    }

    @Test
    void deveRejeitarInscricaoSemIds() {
        assertThat(validator.validate(new InscricaoRequest(null, null)))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("participanteId", "eventoId");
    }

    private EventoRequest eventoValido() {
        return new EventoRequest(
                "Workshop",
                "Descricao",
                LocalDate.now().plusDays(1),
                LocalTime.of(19, 0),
                30,
                1L,
                1L
        );
    }
}
