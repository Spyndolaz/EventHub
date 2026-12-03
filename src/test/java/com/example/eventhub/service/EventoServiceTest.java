package com.example.eventhub.service;

import com.example.eventhub.dto.evento.EventoRequest;
import com.example.eventhub.dto.evento.EventoResponse;
import com.example.eventhub.exception.BusinessException;
import com.example.eventhub.exception.ConflitoHorarioException;
import com.example.eventhub.exception.EventoEncerradoException;
import com.example.eventhub.exception.EventoLotadoException;
import com.example.eventhub.mapper.EventHubMapper;
import com.example.eventhub.model.Categoria;
import com.example.eventhub.model.Evento;
import com.example.eventhub.model.Local;
import com.example.eventhub.repository.CategoriaRepository;
import com.example.eventhub.repository.EventoRepository;
import com.example.eventhub.repository.InscricaoRepository;
import com.example.eventhub.repository.LocalRepository;
import com.example.eventhub.status.MotivoFechamento;
import com.example.eventhub.status.StatusEvento;
import com.example.eventhub.status.StatusInscricao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventoServiceTest {

    @Mock
    private EventoRepository eventoRepository;
    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private LocalRepository localRepository;
    @Mock
    private InscricaoRepository inscricaoRepository;

    private EventoService service;

    @BeforeEach
    void setUp() {
        service = new EventoService(
                eventoRepository,
                categoriaRepository,
                localRepository,
                inscricaoRepository,
                new EventHubMapper()
        );
    }

    @Test
    void deveCadastrarEventoAberto() {
        Categoria categoria = categoria();
        Local local = local(100);
        EventoRequest request = request(30);

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(localRepository.findById(1L)).thenReturn(Optional.of(local));
        when(eventoRepository.existsByLocalAndDataAndHorario(any(), any(), any()))
                .thenReturn(false);
        when(eventoRepository.save(any(Evento.class))).thenAnswer(invocation -> {
            Evento evento = invocation.getArgument(0);
            evento.setIdEvento(10L);
            return evento;
        });

        EventoResponse response = service.cadastrar(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.status()).isEqualTo(StatusEvento.ABERTO);
        assertThat(response.vagasRestantes()).isEqualTo(30);
        assertThat(response.motivoFechamento()).isNull();
    }

    @Test
    void deveRejeitarLimiteAcimaDaCapacidadeDoLocal() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria()));
        when(localRepository.findById(1L)).thenReturn(Optional.of(local(10)));

        assertThatThrownBy(() -> service.cadastrar(request(20)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("capacidade maxima");
    }

    @Test
    void deveRejeitarCapacidadeDoLocalNulaSemNullPointer() {
        Local localSemCapacidade = local(null);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria()));
        when(localRepository.findById(1L)).thenReturn(Optional.of(localSemCapacidade));

        assertThatThrownBy(() -> service.cadastrar(request(20)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("capacidade maxima do local");
    }

    @Test
    void deveRejeitarConflitoDeHorario() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria()));
        when(localRepository.findById(1L)).thenReturn(Optional.of(local(100)));
        when(eventoRepository.existsByLocalAndDataAndHorario(any(), any(), any()))
                .thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(request(30)))
                .isInstanceOf(ConflitoHorarioException.class);
    }

    @Test
    void deveRejeitarLimiteMenorQueInscricoesAtivas() {
        Evento existente = evento(StatusEvento.ABERTO, null, 10);
        when(eventoRepository.findByIdComRelacionamentos(1L)).thenReturn(Optional.of(existente));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria()));
        when(localRepository.findById(1L)).thenReturn(Optional.of(local(100)));
        when(eventoRepository.existsByLocalAndDataAndHorarioAndIdEventoNot(any(), any(), any(), anyLong()))
                .thenReturn(false);
        when(inscricaoRepository.countByEventoAndStatus(existente, StatusInscricao.ATIVA))
                .thenReturn(5L);

        assertThatThrownBy(() -> service.atualizar(1L, request(3)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inscricoes ativas");
    }

    @Test
    void naoDeveAlterarEventoCancelado() {
        Evento cancelado = evento(StatusEvento.CANCELADO, null, 10);
        when(eventoRepository.findByIdComRelacionamentos(1L)).thenReturn(Optional.of(cancelado));

        assertThatThrownBy(() -> service.atualizar(1L, request(5)))
                .isInstanceOf(EventoEncerradoException.class);
    }

    @Test
    void deveReabrirEventoFechadoPorLotacaoAoAumentarLimite() {
        Evento evento = evento(StatusEvento.FECHADO, MotivoFechamento.LOTACAO, 2);
        when(eventoRepository.findByIdComRelacionamentos(1L)).thenReturn(Optional.of(evento));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria()));
        when(localRepository.findById(1L)).thenReturn(Optional.of(local(100)));
        when(eventoRepository.existsByLocalAndDataAndHorarioAndIdEventoNot(any(), any(), any(), anyLong()))
                .thenReturn(false);
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(2L);
        when(eventoRepository.save(any(Evento.class))).thenAnswer(inv -> inv.getArgument(0));

        EventoResponse response = service.atualizar(1L, request(5));

        assertThat(response.status()).isEqualTo(StatusEvento.ABERTO);
        assertThat(response.motivoFechamento()).isNull();
    }

    @Test
    void naoDeveReabrirAutomaticamenteEventoFechadoManualmenteAoAumentarLimite() {
        Evento evento = evento(StatusEvento.FECHADO, MotivoFechamento.MANUAL, 2);
        when(eventoRepository.findByIdComRelacionamentos(1L)).thenReturn(Optional.of(evento));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria()));
        when(localRepository.findById(1L)).thenReturn(Optional.of(local(100)));
        when(eventoRepository.existsByLocalAndDataAndHorarioAndIdEventoNot(any(), any(), any(), anyLong()))
                .thenReturn(false);
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(2L);
        when(eventoRepository.save(any(Evento.class))).thenAnswer(inv -> inv.getArgument(0));

        EventoResponse response = service.atualizar(1L, request(5));

        assertThat(response.status()).isEqualTo(StatusEvento.FECHADO);
        assertThat(response.motivoFechamento()).isEqualTo(MotivoFechamento.MANUAL);
    }

    @Test
    void deveFecharEventoManualmente() {
        Evento evento = evento(StatusEvento.ABERTO, null, 10);
        when(eventoRepository.findByIdComRelacionamentos(1L)).thenReturn(Optional.of(evento));
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(3L);

        EventoResponse response = service.fechar(1L);

        assertThat(response.status()).isEqualTo(StatusEvento.FECHADO);
        assertThat(response.motivoFechamento()).isEqualTo(MotivoFechamento.MANUAL);
    }

    @Test
    void naoDeveReabrirEventoCancelado() {
        Evento cancelado = evento(StatusEvento.CANCELADO, null, 10);
        when(eventoRepository.findByIdComRelacionamentos(1L)).thenReturn(Optional.of(cancelado));

        assertThatThrownBy(() -> service.reabrir(1L))
                .isInstanceOf(EventoEncerradoException.class);
    }

    @Test
    void naoDeveReabrirEventoLotado() {
        Evento evento = evento(StatusEvento.FECHADO, MotivoFechamento.MANUAL, 2);
        when(eventoRepository.findByIdComRelacionamentos(1L)).thenReturn(Optional.of(evento));
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(2L);

        assertThatThrownBy(() -> service.reabrir(1L))
                .isInstanceOf(EventoLotadoException.class);
    }

    @Test
    void naoDeveExcluirEventoComInscricoes() {
        Evento evento = evento(StatusEvento.ABERTO, null, 10);
        when(eventoRepository.findByIdComRelacionamentos(1L)).thenReturn(Optional.of(evento));
        when(inscricaoRepository.existsByEvento(evento)).thenReturn(true);

        assertThatThrownBy(() -> service.excluir(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inscricoes");

        verify(eventoRepository, never()).delete(any());
    }

    private EventoRequest request(int limite) {
        return new EventoRequest(
                "Evento de teste",
                "Descricao",
                LocalDate.now().plusDays(1),
                LocalTime.of(19, 0),
                limite,
                1L,
                1L
        );
    }

    private Categoria categoria() {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1L);
        categoria.setNome("Tecnologia");
        return categoria;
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

    private Evento evento(StatusEvento status, MotivoFechamento motivo, int limite) {
        Evento evento = new Evento();
        evento.setIdEvento(1L);
        evento.setNome("Evento");
        evento.setDescricao("Descricao");
        evento.setData(LocalDate.now().plusDays(1));
        evento.setHorario(LocalTime.of(19, 0));
        evento.setLimiteParticipantes(limite);
        evento.setStatus(status);
        evento.setMotivoFechamento(motivo);
        evento.setCategoria(categoria());
        evento.setLocal(local(100));
        return evento;
    }
}
