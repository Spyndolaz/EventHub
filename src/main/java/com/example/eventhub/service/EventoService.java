package com.example.eventhub.service;

import com.example.eventhub.dto.evento.EventoRequest;
import com.example.eventhub.dto.evento.EventoResponse;
import com.example.eventhub.exception.BusinessException;
import com.example.eventhub.exception.ConflitoHorarioException;
import com.example.eventhub.exception.EventoEncerradoException;
import com.example.eventhub.exception.EventoLotadoException;
import com.example.eventhub.exception.ResourceNotFoundException;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EventoService {

    private final EventoRepository repository;
    private final CategoriaRepository categoriaRepository;
    private final LocalRepository localRepository;
    private final InscricaoRepository inscricaoRepository;
    private final EventHubMapper mapper;

    public EventoService(
            EventoRepository repository,
            CategoriaRepository categoriaRepository,
            LocalRepository localRepository,
            InscricaoRepository inscricaoRepository,
            EventHubMapper mapper
    ) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
        this.localRepository = localRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.mapper = mapper;
    }

    @Transactional
    public EventoResponse cadastrar(EventoRequest request) {
        Categoria categoria = buscarCategoria(request.categoriaId());
        Local local = buscarLocal(request.localId());

        validarCapacidade(request.limiteParticipantes(), local);
        validarConflitoHorario(local, request.data(), request.horario(), null);

        Evento evento = new Evento();
        evento.setNome(request.nome().trim());
        evento.setDescricao(request.descricao());
        evento.setData(request.data());
        evento.setHorario(request.horario());
        evento.setLimiteParticipantes(request.limiteParticipantes());
        evento.setCategoria(categoria);
        evento.setLocal(local);
        evento.setStatus(StatusEvento.ABERTO);
        evento.setMotivoFechamento(null);

        Evento salvo = repository.save(evento);
        return mapper.toEventoResponse(salvo, 0);
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> listar() {
        Map<Long, Long> inscricoesAtivas = contarInscricoesAtivasPorEvento();
        return repository.findAll()
                .stream()
                .map(evento -> toResponse(evento, inscricoesAtivas))
                .toList();
    }

    @Transactional(readOnly = true)
    public EventoResponse buscarPorId(Long id) {
        Evento evento = buscarEventoComRelacionamentos(id);
        long ativas = inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA);
        return mapper.toEventoResponse(evento, ativas);
    }

    @Transactional
    public EventoResponse atualizar(Long id, EventoRequest request) {
        Evento existente = buscarEventoComRelacionamentos(id);

        if (existente.isCancelado()) {
            throw new EventoEncerradoException("Evento cancelado nao pode ser alterado");
        }

        Categoria categoria = buscarCategoria(request.categoriaId());
        Local local = buscarLocal(request.localId());

        validarCapacidade(request.limiteParticipantes(), local);
        validarConflitoHorario(local, request.data(), request.horario(), id);

        long inscricoesAtivas = inscricaoRepository.countByEventoAndStatus(
                existente,
                StatusInscricao.ATIVA
        );

        if (request.limiteParticipantes() < inscricoesAtivas) {
            throw new BusinessException(
                    "O novo limite nao pode ser inferior ao numero de inscricoes ativas"
            );
        }

        existente.setNome(request.nome().trim());
        existente.setDescricao(request.descricao());
        existente.setData(request.data());
        existente.setHorario(request.horario());
        existente.setLimiteParticipantes(request.limiteParticipantes());
        existente.setCategoria(categoria);
        existente.setLocal(local);
        existente.sincronizarLotacao(inscricoesAtivas);

        Evento atualizado = repository.save(existente);
        return mapper.toEventoResponse(atualizado, inscricoesAtivas);
    }

    @Transactional
    public void excluir(Long id) {
        Evento evento = buscarEventoComRelacionamentos(id);

        if (inscricaoRepository.existsByEvento(evento)) {
            throw new BusinessException(
                    "Nao e possivel excluir um evento que possui inscricoes"
            );
        }

        repository.delete(evento);
    }

    @Transactional
    public EventoResponse fechar(Long id) {
        Evento evento = buscarEventoComRelacionamentos(id);
        validarEventoNaoCancelado(evento);

        if (!evento.isAberto()) {
            throw new BusinessException("O evento ja esta fechado");
        }

        evento.setStatus(StatusEvento.FECHADO);
        evento.setMotivoFechamento(MotivoFechamento.MANUAL);

        return mapper.toEventoResponse(evento, contarAtivas(evento));
    }

    @Transactional
    public EventoResponse reabrir(Long id) {
        Evento evento = buscarEventoComRelacionamentos(id);
        validarEventoNaoCancelado(evento);

        if (evento.isAberto()) {
            throw new BusinessException("O evento ja esta aberto");
        }

        long inscricoesAtivas = contarAtivas(evento);

        if (inscricoesAtivas >= evento.getLimiteParticipantes()) {
            throw new EventoLotadoException(
                    "Nao e possivel reabrir: o evento esta lotado"
            );
        }

        evento.setStatus(StatusEvento.ABERTO);
        evento.setMotivoFechamento(null);

        return mapper.toEventoResponse(evento, inscricoesAtivas);
    }

    @Transactional
    public EventoResponse cancelar(Long id) {
        Evento evento = buscarEventoComRelacionamentos(id);
        validarEventoNaoCancelado(evento);

        evento.setStatus(StatusEvento.CANCELADO);
        evento.setMotivoFechamento(null);

        return mapper.toEventoResponse(evento, contarAtivas(evento));
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> buscarPorNome(String nome) {
        Map<Long, Long> inscricoesAtivas = contarInscricoesAtivasPorEvento();
        return repository.findByNomeContainingIgnoreCase(nome)
                .stream()
                .map(evento -> toResponse(evento, inscricoesAtivas))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> buscarPorCategoria(Long categoriaId) {
        Categoria categoria = buscarCategoria(categoriaId);
        Map<Long, Long> inscricoesAtivas = contarInscricoesAtivasPorEvento();
        return repository.findByCategoria(categoria)
                .stream()
                .map(evento -> toResponse(evento, inscricoesAtivas))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> buscarPorLocal(Long localId) {
        Local local = buscarLocal(localId);
        Map<Long, Long> inscricoesAtivas = contarInscricoesAtivasPorEvento();
        return repository.findByLocal(local)
                .stream()
                .map(evento -> toResponse(evento, inscricoesAtivas))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> buscarPorStatus(StatusEvento statusEvento) {
        Map<Long, Long> inscricoesAtivas = contarInscricoesAtivasPorEvento();
        return repository.findByStatus(statusEvento)
                .stream()
                .map(evento -> toResponse(evento, inscricoesAtivas))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> buscarPorData(LocalDate data) {
        Map<Long, Long> inscricoesAtivas = contarInscricoesAtivasPorEvento();
        return repository.findByData(data)
                .stream()
                .map(evento -> toResponse(evento, inscricoesAtivas))
                .toList();
    }

    public void validarCapacidade(Integer limite, Local local) {
        if (local.getCapacidadeMaxima() == null || local.getCapacidadeMaxima() <= 0) {
            throw new BusinessException(
                    "A capacidade maxima do local nao esta configurada corretamente"
            );
        }

        if (limite == null || limite <= 0) {
            throw new BusinessException("O limite de participantes deve ser maior que zero");
        }

        if (limite > local.getCapacidadeMaxima()) {
            throw new BusinessException(
                    "O limite de participantes excede a capacidade maxima do local"
            );
        }
    }

    private void validarConflitoHorario(
            Local local,
            LocalDate data,
            java.time.LocalTime horario,
            Long idEvento
    ) {
        boolean conflito = idEvento == null
                ? repository.existsByLocalAndDataAndHorario(local, data, horario)
                : repository.existsByLocalAndDataAndHorarioAndIdEventoNot(
                        local,
                        data,
                        horario,
                        idEvento
                );

        if (conflito) {
            throw new ConflitoHorarioException(
                    "Ja existe um evento nesse local, data e horario"
            );
        }
    }

    private void validarEventoNaoCancelado(Evento evento) {
        if (evento.isCancelado()) {
            throw new EventoEncerradoException(
                    "Evento cancelado nao pode ser reaberto ou alterado"
            );
        }
    }

    private long contarAtivas(Evento evento) {
        return inscricaoRepository.countByEventoAndStatus(evento, StatusInscricao.ATIVA);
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

    private EventoResponse toResponse(Evento evento, Map<Long, Long> inscricoesAtivas) {
        long ativas = inscricoesAtivas.getOrDefault(evento.getIdEvento(), 0L);
        return mapper.toEventoResponse(evento, ativas);
    }

    private Evento buscarEventoComRelacionamentos(Long id) {
        return repository.findByIdComRelacionamentos(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento nao encontrado"));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria nao encontrada"));
    }

    private Local buscarLocal(Long id) {
        return localRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Local nao encontrado"));
    }
}
