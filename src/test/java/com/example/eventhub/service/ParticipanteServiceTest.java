package com.example.eventhub.service;

import com.example.eventhub.dto.participante.ParticipanteRequest;
import com.example.eventhub.dto.participante.ParticipanteResponse;
import com.example.eventhub.exception.BusinessException;
import com.example.eventhub.exception.ResourceNotFoundException;
import com.example.eventhub.model.Participante;
import com.example.eventhub.repository.InscricaoRepository;
import com.example.eventhub.repository.ParticipanteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParticipanteServiceTest {

    @Mock
    private ParticipanteRepository repository;
    @Mock
    private InscricaoRepository inscricaoRepository;

    private ParticipanteService service;

    @BeforeEach
    void setUp() {
        service = new ParticipanteService(repository, inscricaoRepository);
    }

    @Test
    void deveCadastrarParticipanteNormalizandoDados() {
        when(repository.existsByCpf("12345678901")).thenReturn(false);
        when(repository.existsByEmailIgnoreCase("ana@example.com")).thenReturn(false);
        when(repository.save(any(Participante.class))).thenAnswer(invocation -> {
            Participante participante = invocation.getArgument(0);
            participante.setIdParticipante(1L);
            return participante;
        });

        ParticipanteResponse response = service.cadastrar(
                new ParticipanteRequest(
                        "  Ana Souza  ",
                        "123.456.789-01",
                        "  ANA@EXAMPLE.COM ",
                        "(47) 99999-0000"
                )
        );

        assertThat(response.nome()).isEqualTo("Ana Souza");
        assertThat(response.cpf()).isEqualTo("12345678901");
        assertThat(response.email()).isEqualTo("ana@example.com");
        assertThat(response.telefone()).isEqualTo("47999990000");
    }

    @Test
    void deveRejeitarCpfDuplicado() {
        when(repository.existsByCpf("12345678901")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(request()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("CPF");
    }

    @Test
    void deveRejeitarEmailDuplicado() {
        when(repository.existsByCpf(any())).thenReturn(false);
        when(repository.existsByEmailIgnoreCase("ana@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(request()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("e-mail");
    }

    @Test
    void deveRetornarErroQuandoParticipanteNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void naoDeveExcluirParticipanteComInscricoes() {
        Participante participante = participante();
        when(repository.findById(1L)).thenReturn(Optional.of(participante));
        when(inscricaoRepository.existsByParticipante(participante)).thenReturn(true);

        assertThatThrownBy(() -> service.excluir(1L))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).delete(any());
    }

    private ParticipanteRequest request() {
        return new ParticipanteRequest(
                "Ana Souza",
                "123.456.789-01",
                "ana@example.com",
                "(47) 99999-0000"
        );
    }

    private Participante participante() {
        Participante participante = new Participante();
        participante.setIdParticipante(1L);
        participante.setNome("Ana Souza");
        participante.setCpf("12345678901");
        participante.setEmail("ana@example.com");
        participante.setTelefone("47999990000");
        return participante;
    }
}
