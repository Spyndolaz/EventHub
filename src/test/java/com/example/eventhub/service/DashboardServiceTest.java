package com.example.eventhub.service;

import com.example.eventhub.dto.dashboard.DashboardResponse;
import com.example.eventhub.dto.dashboard.InscricoesPorMesResponse;
import com.example.eventhub.mapper.EventHubMapper;
import com.example.eventhub.model.Categoria;
import com.example.eventhub.model.Evento;
import com.example.eventhub.repository.CategoriaRepository;
import com.example.eventhub.repository.EventoRepository;
import com.example.eventhub.repository.InscricaoRepository;
import com.example.eventhub.repository.ParticipanteRepository;
import com.example.eventhub.status.StatusInscricao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private EventoRepository eventoRepository;
    @Mock
    private ParticipanteRepository participanteRepository;
    @Mock
    private InscricaoRepository inscricaoRepository;
    @Mock
    private CategoriaRepository categoriaRepository;

    private DashboardService service;

    @BeforeEach
    void setUp() {
        service = new DashboardService(
                eventoRepository,
                participanteRepository,
                inscricaoRepository,
                categoriaRepository,
                new EventHubMapper()
        );
    }

    @Test
    void deveRetornarDashboardVazioSemLancarExcecao() {
        when(eventoRepository.count()).thenReturn(0L);
        when(participanteRepository.count()).thenReturn(0L);
        when(inscricaoRepository.count()).thenReturn(0L);
        when(inscricaoRepository.countByStatus(StatusInscricao.ATIVA)).thenReturn(0L);
        when(inscricaoRepository.countByStatus(StatusInscricao.CANCELADA)).thenReturn(0L);
        when(eventoRepository.findByData(any(LocalDate.class))).thenReturn(List.of());
        when(eventoRepository.findByDataAfter(any(LocalDate.class))).thenReturn(List.of());
        when(eventoRepository.findIdsOrderByInscricoesAtivas(any(), any()))
                .thenReturn(List.of());
        when(categoriaRepository.findMaisUtilizadas(any())).thenReturn(List.of());
        when(eventoRepository.participantesPorEvento(any())).thenReturn(List.of());
        when(inscricaoRepository.inscricoesPorMes(any())).thenReturn(List.of());
        when(inscricaoRepository.countInscricoesAtivasPorEvento(any()))
                .thenReturn(List.of());

        DashboardResponse response = service.dashboard();

        assertThat(response.totalEventos()).isZero();
        assertThat(response.totalInscricoes()).isZero();
        assertThat(response.eventoMaisPopular()).isNull();
        assertThat(response.categoriaMaisUtilizada()).isNull();
        assertThat(response.eventosHoje()).isEmpty();
        assertThat(response.eventosFuturos()).isEmpty();
        assertThat(response.inscricoesPorMes()).isEmpty();
    }

    @Test
    void deveAgruparInscricoesPorAnoEMes() {
        when(inscricaoRepository.inscricoesPorMes(StatusInscricao.ATIVA))
                .thenReturn(List.of(
                        new Object[]{2025, 1, 10L, 7L},
                        new Object[]{2026, 1, 5L, 3L}
                ));

        List<InscricoesPorMesResponse> response = service.inscricoesPorMes();

        assertThat(response).hasSize(2);
        assertThat(response.get(0).ano()).isEqualTo(2025);
        assertThat(response.get(0).mes()).isEqualTo(1);
        assertThat(response.get(0).totalInscricoes()).isEqualTo(10L);
        assertThat(response.get(0).inscricoesAtivas()).isEqualTo(7L);
        assertThat(response.get(1).ano()).isEqualTo(2026);
    }

    @Test
    void deveCalcularEventoMaisPopular() {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1L);
        categoria.setNome("Tecnologia");

        Evento evento = new Evento();
        evento.setIdEvento(1L);
        evento.setNome("Workshop");
        evento.setData(LocalDate.now());
        evento.setHorario(LocalTime.of(9, 0));
        evento.setLimiteParticipantes(10);
        evento.setStatus(com.example.eventhub.status.StatusEvento.ABERTO);
        evento.setCategoria(categoria);

        com.example.eventhub.model.Local local = new com.example.eventhub.model.Local();
        local.setIdLocal(1L);
        local.setNome("Auditorio");
        local.setCidade("Joinville");
        local.setEndereco("Rua A, 1");
        local.setCapacidadeMaxima(100);
        evento.setLocal(local);

        when(eventoRepository.findIdsOrderByInscricoesAtivas(any(), any()))
                .thenReturn(List.of(1L));
        when(eventoRepository.findByIdComRelacionamentos(1L))
                .thenReturn(java.util.Optional.of(evento));
        when(inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA))
                .thenReturn(4L);

        var response = service.eventoMaisPopular();

        assertThat(response).isNotNull();
        assertThat(response.nome()).isEqualTo("Workshop");
        assertThat(response.inscricoesAtivas()).isEqualTo(4L);
        assertThat(response.vagasRestantes()).isEqualTo(6L);
    }
}
