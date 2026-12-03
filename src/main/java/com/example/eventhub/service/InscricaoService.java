package com.example.eventhub.service;

import com.example.eventhub.dto.inscricao.InscricaoRequest;
import com.example.eventhub.dto.inscricao.InscricaoResponse;
import com.example.eventhub.exception.BusinessException;
import com.example.eventhub.exception.EventoEncerradoException;
import com.example.eventhub.exception.EventoLotadoException;
import com.example.eventhub.exception.InscricaoDuplicadaException;
import com.example.eventhub.exception.ResourceNotFoundException;
import com.example.eventhub.mapper.EventHubMapper;
import com.example.eventhub.model.Evento;
import com.example.eventhub.model.Inscricao;
import com.example.eventhub.model.Participante;
import com.example.eventhub.repository.EventoRepository;
import com.example.eventhub.repository.InscricaoRepository;
import com.example.eventhub.repository.ParticipanteRepository;
import com.example.eventhub.status.StatusInscricao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class InscricaoService {

    private final InscricaoRepository repository;
    private final EventoRepository eventoRepository;
    private final ParticipanteRepository participanteRepository;
    private final EventHubMapper mapper;

    public InscricaoService(
            InscricaoRepository repository,
            EventoRepository eventoRepository,
            ParticipanteRepository participanteRepository,
            EventHubMapper mapper
    ) {
        this.repository = repository;
        this.eventoRepository = eventoRepository;
        this.participanteRepository = participanteRepository;
        this.mapper = mapper;
    }

    @Transactional
    public InscricaoResponse cadastrar(InscricaoRequest request) {
        Evento evento = buscarEventoParaEscrita(request.eventoId());
        Participante participante = participanteRepository.findById(request.participanteId())
                .orElseThrow(() -> new ResourceNotFoundException("Participante nao encontrado"));

        if (!evento.isAberto()) {
            throw new EventoEncerradoException(
                    evento.isCancelado()
                            ? "Evento cancelado nao aceita inscricoes"
                            : "Evento fechado nao aceita inscricoes"
            );
        }

        long inscricoesAtivas = repository.countByEventoAndStatus(
                evento,
                StatusInscricao.ATIVA
        );

        if (inscricoesAtivas >= evento.getLimiteParticipantes()) {
            throw new EventoLotadoException("Evento sem vagas disponiveis");
        }

        Inscricao inscricao = repository
                .findByParticipanteAndEvento(participante, evento)
                .orElse(null);

        if (inscricao != null && inscricao.getStatus() == StatusInscricao.ATIVA) {
            throw new InscricaoDuplicadaException(
                    "Participante ja inscrito neste evento"
            );
        }

        if (inscricao == null) {
            inscricao = new Inscricao();
            inscricao.setParticipante(participante);
            inscricao.setEvento(evento);
        }

        inscricao.setDataInscricao(LocalDate.now());
        inscricao.setStatus(StatusInscricao.ATIVA);

        Inscricao salva = repository.save(inscricao);
        sincronizarLotacao(evento);

        return mapper.toInscricaoResponse(salva);
    }

    @Transactional
    public InscricaoResponse cancelarInscricao(Long id) {
        Inscricao inscricao = repository.findByIdComRelacionamentos(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inscricao nao encontrada"));

        Evento evento = buscarEventoParaEscrita(inscricao.getEvento().getIdEvento());

        if (inscricao.getStatus() == StatusInscricao.CANCELADA) {
            throw new BusinessException("Esta inscricao ja foi cancelada");
        }

        inscricao.setStatus(StatusInscricao.CANCELADA);
        repository.save(inscricao);
        sincronizarLotacao(evento);

        return mapper.toInscricaoResponse(inscricao);
    }

    @Transactional(readOnly = true)
    public List<InscricaoResponse> listar() {
        return repository.findAll()
                .stream()
                .map(mapper::toInscricaoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InscricaoResponse> listarPorEvento(Long eventoId) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new ResourceNotFoundException("Evento nao encontrado"));
        return repository.findByEvento(evento)
                .stream()
                .map(mapper::toInscricaoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InscricaoResponse> listarPorParticipante(Long participanteId) {
        Participante participante = participanteRepository.findById(participanteId)
                .orElseThrow(() -> new ResourceNotFoundException("Participante nao encontrado"));
        return repository.findByParticipante(participante)
                .stream()
                .map(mapper::toInscricaoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InscricaoResponse> listarPorStatus(StatusInscricao status) {
        return repository.findByStatus(status)
                .stream()
                .map(mapper::toInscricaoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public InscricaoResponse buscarPorId(Long id) {
        Inscricao inscricao = repository.findByIdComRelacionamentos(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inscricao nao encontrada"));
        return mapper.toInscricaoResponse(inscricao);
    }

    private Evento buscarEventoParaEscrita(Long eventoId) {
        return eventoRepository.findByIdForUpdate(eventoId)
                .orElseThrow(() -> new ResourceNotFoundException("Evento nao encontrado"));
    }

    private void sincronizarLotacao(Evento evento) {
        long inscricoesAtivas = repository.countByEventoAndStatus(
                evento,
                StatusInscricao.ATIVA
        );
        evento.sincronizarLotacao(inscricoesAtivas);
    }
}
