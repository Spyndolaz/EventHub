package com.example.eventhub.service;

import com.example.eventhub.dto.inscricao.InscricaoRequest;
import com.example.eventhub.dto.inscricao.InscricaoResponse;
import com.example.eventhub.exception.BusinessException;
import com.example.eventhub.exception.EventoEncerradoException;
import com.example.eventhub.exception.EventoLotadoException;
import com.example.eventhub.exception.InscricaoDuplicadaException;
import com.example.eventhub.exception.ResourceNotFoundException;
import com.example.eventhub.mapper.EventHubMapper;
import com.example.eventhub.model.Categoria;
import com.example.eventhub.model.Evento;
import com.example.eventhub.model.Inscricao;
import com.example.eventhub.model.Local;
import com.example.eventhub.model.Participante;
import com.example.eventhub.repository.EventoRepository;
import com.example.eventhub.repository.InscricaoRepository;
import com.example.eventhub.repository.ParticipanteRepository;
import com.example.eventhub.status.MotivoFechamento;
import com.example.eventhub.status.StatusEvento;
import com.example.eventhub.status.StatusInscricao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InscricaoServiceTest {

    @Mock
    private InscricaoRepository inscricaoRepository;
    @Mock
    private EventoRepository eventoRepository;
    @Mock
    private ParticipanteRepository participanteRepository;

    private InscricaoService service;

    @BeforeEach
    void setUp() {
        service = new InscricaoService(
                inscricaoRepository,
                eventoRepository,
                participanteRepository,
                new EventHubMapper()
        );
    }

    @Test
    void deveInscreverParticipanteEmEventoDisponivel() {
        Evento evento = evento(StatusEvento.ABERTO, null, 10);
        Participante participante = participante();

        when(eventoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(evento));
        when(participanteRepository.findById(1L)).thenReturn(Optional.of(participante));
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(0L);
        when(inscricaoRepository.findByParticipanteAndEvento(participante, evento))
                .thenReturn(Optional.empty());
        when(inscricaoRepository.save(any(Inscricao.class))).thenAnswer(invocation -> {
            Inscricao inscricao = invocation.getArgument(0);
            inscricao.setIdInscricao(50L);
            return inscricao;
        });

        InscricaoResponse response = service.cadastrar(new InscricaoRequest(1L, 1L));

        assertThat(response.id()).isEqualTo(50L);
        assertThat(response.status()).isEqualTo(StatusInscricao.ATIVA);
        assertThat(response.dataInscricao()).isEqualTo(LocalDate.now());
    }

    @Test
    void deveRejeitarInscricaoDuplicadaAtiva() {
        Evento evento = evento(StatusEvento.ABERTO, null, 10);
        Participante participante = participante();
        Inscricao existente = inscricao(evento, participante, StatusInscricao.ATIVA);

        when(eventoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(evento));
        when(participanteRepository.findById(1L)).thenReturn(Optional.of(participante));
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(1L);
        when(inscricaoRepository.findByParticipanteAndEvento(participante, evento))
                .thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.cadastrar(new InscricaoRequest(1L, 1L)))
                .isInstanceOf(InscricaoDuplicadaException.class);
    }

    @Test
    void deveReativarInscricaoCancelada() {
        Evento evento = evento(StatusEvento.ABERTO, null, 3);
        Participante participante = participante();
        Inscricao cancelada = inscricao(evento, participante, StatusInscricao.CANCELADA);

        when(eventoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(evento));
        when(participanteRepository.findById(1L)).thenReturn(Optional.of(participante));
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(1L, 2L);
        when(inscricaoRepository.findByParticipanteAndEvento(participante, evento))
                .thenReturn(Optional.of(cancelada));
        when(inscricaoRepository.save(any(Inscricao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InscricaoResponse response = service.cadastrar(new InscricaoRequest(1L, 1L));

        assertThat(response.status()).isEqualTo(StatusInscricao.ATIVA);
        verify(inscricaoRepository).save(cancelada);
    }

    @Test
    void deveRejeitarInscricaoEmEventoLotado() {
        Evento evento = evento(StatusEvento.ABERTO, null, 2);
        Participante participante = participante();

        when(eventoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(evento));
        when(participanteRepository.findById(1L)).thenReturn(Optional.of(participante));
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(2L);

        assertThatThrownBy(() -> service.cadastrar(new InscricaoRequest(1L, 1L)))
                .isInstanceOf(EventoLotadoException.class);
    }

    @Test
    void deveRejeitarInscricaoEmEventoFechado() {
        Evento evento = evento(StatusEvento.FECHADO, MotivoFechamento.MANUAL, 10);
        when(eventoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(evento));
        when(participanteRepository.findById(1L)).thenReturn(Optional.of(participante()));

        assertThatThrownBy(() -> service.cadastrar(new InscricaoRequest(1L, 1L)))
                .isInstanceOf(EventoEncerradoException.class);
    }

    @Test
    void deveRejeitarInscricaoEmEventoCancelado() {
        Evento evento = evento(StatusEvento.CANCELADO, null, 10);
        when(eventoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(evento));
        when(participanteRepository.findById(1L)).thenReturn(Optional.of(participante()));

        assertThatThrownBy(() -> service.cadastrar(new InscricaoRequest(1L, 1L)))
                .isInstanceOf(EventoEncerradoException.class)
                .hasMessageContaining("cancelado");
    }

    @Test
    void deveFecharEventoPorLotacaoAoPreencherUltimaVaga() {
        Evento evento = evento(StatusEvento.ABERTO, null, 1);
        Participante participante = participante();

        when(eventoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(evento));
        when(participanteRepository.findById(1L)).thenReturn(Optional.of(participante));
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(0L, 1L);
        when(inscricaoRepository.findByParticipanteAndEvento(participante, evento))
                .thenReturn(Optional.empty());
        when(inscricaoRepository.save(any(Inscricao.class))).thenAnswer(invocation -> {
            Inscricao inscricao = invocation.getArgument(0);
            inscricao.setIdInscricao(10L);
            return inscricao;
        });

        service.cadastrar(new InscricaoRequest(1L, 1L));

        assertThat(evento.getStatus()).isEqualTo(StatusEvento.FECHADO);
        assertThat(evento.getMotivoFechamento()).isEqualTo(MotivoFechamento.LOTACAO);
    }

    @Test
    void deveCancelarInscricaoEReabrirEventoFechadoPorLotacao() {
        Evento evento = evento(StatusEvento.FECHADO, MotivoFechamento.LOTACAO, 2);
        Participante participante = participante();
        Inscricao inscricao = inscricao(evento, participante, StatusInscricao.ATIVA);

        when(inscricaoRepository.findByIdComRelacionamentos(1L))
                .thenReturn(Optional.of(inscricao));
        when(eventoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(evento));
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(1L);
        when(inscricaoRepository.save(any(Inscricao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InscricaoResponse response = service.cancelarInscricao(1L);

        assertThat(response.status()).isEqualTo(StatusInscricao.CANCELADA);
        assertThat(evento.getStatus()).isEqualTo(StatusEvento.ABERTO);
        assertThat(evento.getMotivoFechamento()).isNull();
    }

    @Test
    void naoDeveReabrirEventoFechadoManualmenteAoCancularInscricao() {
        Evento evento = evento(StatusEvento.FECHADO, MotivoFechamento.MANUAL, 2);
        Participante participante = participante();
        Inscricao inscricao = inscricao(evento, participante, StatusInscricao.ATIVA);

        when(inscricaoRepository.findByIdComRelacionamentos(1L))
                .thenReturn(Optional.of(inscricao));
        when(eventoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(evento));
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(1L);
        when(inscricaoRepository.save(any(Inscricao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.cancelarInscricao(1L);

        assertThat(evento.getStatus()).isEqualTo(StatusEvento.FECHADO);
        assertThat(evento.getMotivoFechamento()).isEqualTo(MotivoFechamento.MANUAL);
    }

    @Test
    void naoDeveCancelarInscricaoJaCancelada() {
        Evento evento = evento(StatusEvento.ABERTO, null, 10);
        Inscricao inscricao = inscricao(
                evento,
                participante(),
                StatusInscricao.CANCELADA
        );

        when(inscricaoRepository.findByIdComRelacionamentos(1L))
                .thenReturn(Optional.of(inscricao));
        when(eventoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(evento));

        assertThatThrownBy(() -> service.cancelarInscricao(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("ja foi cancelada");
    }

    @Test
    void deveRetornarErroQuandoInscricaoNaoExiste() {
        when(inscricaoRepository.findByIdComRelacionamentos(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancelarInscricao(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private InscricaoRequest request() {
        return new InscricaoRequest(1L, 1L);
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

    private Evento evento(StatusEvento status, MotivoFechamento motivo, int limite) {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1L);
        categoria.setNome("Tecnologia");

        Local local = new Local();
        local.setIdLocal(1L);
        local.setNome("Auditorio");
        local.setCidade("Joinville");
        local.setEndereco("Rua A, 1");
        local.setCapacidadeMaxima(100);

        Evento evento = new Evento();
        evento.setIdEvento(1L);
        evento.setNome("Evento");
        evento.setData(LocalDate.now().plusDays(1));
        evento.setHorario(java.time.LocalTime.of(19, 0));
        evento.setLimiteParticipantes(limite);
        evento.setStatus(status);
        evento.setMotivoFechamento(motivo);
        evento.setCategoria(categoria);
        evento.setLocal(local);
        return evento;
    }

    private Inscricao inscricao(
            Evento evento,
            Participante participante,
            StatusInscricao status
    ) {
        Inscricao inscricao = new Inscricao();
        inscricao.setIdInscricao(1L);
        inscricao.setDataInscricao(LocalDate.now());
        inscricao.setStatus(status);
        inscricao.setEvento(evento);
        inscricao.setParticipante(participante);
        return inscricao;
    }
}
