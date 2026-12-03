package com.example.eventhub.service;

import com.example.eventhub.dto.local.LocalRequest;
import com.example.eventhub.dto.local.LocalResponse;
import com.example.eventhub.exception.BusinessException;
import com.example.eventhub.exception.ResourceNotFoundException;
import com.example.eventhub.model.Evento;
import com.example.eventhub.model.Local;
import com.example.eventhub.repository.EventoRepository;
import com.example.eventhub.repository.LocalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalServiceTest {

    @Mock
    private LocalRepository repository;
    @Mock
    private EventoRepository eventoRepository;

    private LocalService service;

    @BeforeEach
    void setUp() {
        service = new LocalService(repository, eventoRepository);
    }

    @Test
    void deveCadastrarLocal() {
        when(repository.existsByNomeIgnoreCaseAndCidadeIgnoreCase(
                "Auditorio",
                "Joinville"
        )).thenReturn(false);
        when(repository.save(any(Local.class))).thenAnswer(invocation -> {
            Local local = invocation.getArgument(0);
            local.setIdLocal(1L);
            return local;
        });

        LocalResponse response = service.cadastrar(
                new LocalRequest(" Auditorio ", " Joinville ", "Rua A, 1", 100)
        );

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Auditorio");
        assertThat(response.cidade()).isEqualTo("Joinville");
    }

    @Test
    void deveRejeitarLocalDuplicado() {
        when(repository.existsByNomeIgnoreCaseAndCidadeIgnoreCase(
                "Auditorio",
                "Joinville"
        )).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(
                new LocalRequest("Auditorio", "Joinville", "Rua A, 1", 100)
        )).isInstanceOf(BusinessException.class);
    }

    @Test
    void deveImpedirReducaoDeCapacidadeAbaixoDoLimiteDeEvento() {
        Local local = local(100);
        Evento evento = new Evento();
        evento.setLimiteParticipantes(80);
        local.setEventos(List.of(evento));

        when(repository.findById(1L)).thenReturn(Optional.of(local));
        when(repository.existsByNomeIgnoreCaseAndCidadeIgnoreCaseAndIdLocalNot(
                "Auditorio",
                "Joinville",
                1L
        )).thenReturn(false);
        when(eventoRepository.existsByLocal(local)).thenReturn(true);

        assertThatThrownBy(() -> service.atualizar(
                1L,
                new LocalRequest("Auditorio", "Joinville", "Rua A, 1", 50)
        )).isInstanceOf(BusinessException.class)
                .hasMessageContaining("capacidade");
    }

    @Test
    void naoDeveExcluirLocalComEventos() {
        Local local = local(100);

        when(repository.findById(1L)).thenReturn(Optional.of(local));
        when(eventoRepository.existsByLocal(local)).thenReturn(true);

        assertThatThrownBy(() -> service.excluir(1L))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).delete(any());
    }

    @Test
    void deveRetornarErroQuandoLocalNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private Local local(Integer capacidade) {
        Local local = new Local();
        local.setIdLocal(1L);
        local.setNome("Auditorio");
        local.setCidade("Joinville");
        local.setEndereco("Rua A, 1");
        local.setCapacidadeMaxima(capacidade);
        return local;
    }
}
