package com.example.eventhub.service;

import com.example.eventhub.dto.categoria.CategoriaResumoResponse;
import com.example.eventhub.dto.dashboard.DashboardResponse;
import com.example.eventhub.dto.dashboard.InscricoesPorMesResponse;
import com.example.eventhub.dto.dashboard.ParticipantesPorEventoResponse;
import com.example.eventhub.dto.evento.EventoResponse;
import com.example.eventhub.exception.ResourceNotFoundException;
import com.example.eventhub.mapper.EventHubMapper;
import com.example.eventhub.model.Categoria;
import com.example.eventhub.model.Evento;
import com.example.eventhub.repository.CategoriaRepository;
import com.example.eventhub.repository.EventoRepository;
import com.example.eventhub.repository.InscricaoRepository;
import com.example.eventhub.repository.ParticipanteRepository;
import com.example.eventhub.status.StatusInscricao;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final EventoRepository eventoRepository;
    private final ParticipanteRepository participanteRepository;
    private final InscricaoRepository inscricaoRepository;
    private final CategoriaRepository categoriaRepository;
    private final EventHubMapper mapper;

    public DashboardService(
            EventoRepository eventoRepository,
            ParticipanteRepository participanteRepository,
            InscricaoRepository inscricaoRepository,
            CategoriaRepository categoriaRepository,
            EventHubMapper mapper
    ) {
        this.eventoRepository = eventoRepository;
        this.participanteRepository = participanteRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.categoriaRepository = categoriaRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        Map<Long, Long> inscricoesAtivas = contarInscricoesAtivasPorEvento();

        return new DashboardResponse(
                eventoRepository.count(),
                participanteRepository.count(),
                inscricaoRepository.count(),
                inscricaoRepository.countByStatus(StatusInscricao.ATIVA),
                inscricaoRepository.countByStatus(StatusInscricao.CANCELADA),
                eventosHoje(inscricoesAtivas),
                eventosFuturos(inscricoesAtivas),
                eventoMaisPopular(),
                categoriaMaisUtilizada(),
                participantesPorEvento(),
                inscricoesPorMes()
        );
    }

    @Transactional(readOnly = true)
    public long totalEventos() {
        return eventoRepository.count();
    }

    @Transactional(readOnly = true)
    public long totalParticipantes() {
        return participanteRepository.count();
    }

    @Transactional(readOnly = true)
    public long totalInscricoes() {
        return inscricaoRepository.count();
    }

    @Transactional(readOnly = true)
    public long totalInscricoesAtivas() {
        return inscricaoRepository.countByStatus(StatusInscricao.ATIVA);
    }

    @Transactional(readOnly = true)
    public long totalInscricoesCanceladas() {
        return inscricaoRepository.countByStatus(StatusInscricao.CANCELADA);
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> eventosHoje() {
        return eventosHoje(contarInscricoesAtivasPorEvento());
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> eventosFuturos() {
        return eventosFuturos(contarInscricoesAtivasPorEvento());
    }

    @Transactional(readOnly = true)
    public EventoResponse eventoMaisPopular() {
        List<Long> ids = eventoRepository.findIdsOrderByInscricoesAtivas(
                StatusInscricao.ATIVA,
                PageRequest.of(0, 1)
        );

        if (ids.isEmpty()) {
            return null;
        }

        Evento evento = eventoRepository.findByIdComRelacionamentos(ids.get(0))
                .orElseThrow(() -> new ResourceNotFoundException("Evento nao encontrado"));

        long ativas = inscricaoRepository.countByEventoAndStatus(
                evento,
                StatusInscricao.ATIVA
        );
        return mapper.toEventoResponse(evento, ativas);
    }

    @Transactional(readOnly = true)
    public CategoriaResumoResponse categoriaMaisUtilizada() {
        List<Categoria> categorias = categoriaRepository.findMaisUtilizadas(
                PageRequest.of(0, 1)
        );

        if (categorias.isEmpty()) {
            return null;
        }

        return mapper.toCategoriaResumo(categorias.get(0));
    }

    @Transactional(readOnly = true)
    public List<ParticipantesPorEventoResponse> participantesPorEvento() {
        return eventoRepository.participantesPorEvento(StatusInscricao.ATIVA)
                .stream()
                .map(linha -> new ParticipantesPorEventoResponse(
                        (Long) linha[0],
                        (String) linha[1],
                        ((Number) linha[2]).longValue()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InscricoesPorMesResponse> inscricoesPorMes() {
        return inscricaoRepository.inscricoesPorMes(StatusInscricao.ATIVA)
                .stream()
                .map(linha -> new InscricoesPorMesResponse(
                        ((Number) linha[0]).intValue(),
                        ((Number) linha[1]).intValue(),
                        ((Number) linha[2]).longValue(),
                        linha[3] == null ? 0L : ((Number) linha[3]).longValue()
                ))
                .toList();
    }

    private List<EventoResponse> eventosHoje(Map<Long, Long> inscricoesAtivas) {
        return eventoRepository.findByData(LocalDate.now())
                .stream()
                .map(evento -> mapper.toEventoResponse(
                        evento,
                        inscricoesAtivas.getOrDefault(evento.getIdEvento(), 0L)
                ))
                .toList();
    }

    private List<EventoResponse> eventosFuturos(Map<Long, Long> inscricoesAtivas) {
        return eventoRepository.findByDataAfter(LocalDate.now())
                .stream()
                .map(evento -> mapper.toEventoResponse(
                        evento,
                        inscricoesAtivas.getOrDefault(evento.getIdEvento(), 0L)
                ))
                .toList();
    }

    private Map<Long, Long> contarInscricoesAtivasPorEvento() {
        Map<Long, Long> resultado = new HashMap<>();
        for (Object[] linha : inscricaoRepository.countInscricoesAtivasPorEvento(
                StatusInscricao.ATIVA
        )) {
            resultado.put((Long) linha[0], ((Number) linha[1]).longValue());
        }
        return resultado;
    }
}
