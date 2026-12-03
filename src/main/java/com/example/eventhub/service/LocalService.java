package com.example.eventhub.service;

import com.example.eventhub.dto.local.LocalRequest;
import com.example.eventhub.dto.local.LocalResponse;
import com.example.eventhub.exception.BusinessException;
import com.example.eventhub.exception.ResourceNotFoundException;
import com.example.eventhub.model.Local;
import com.example.eventhub.repository.EventoRepository;
import com.example.eventhub.repository.LocalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LocalService {

    private final LocalRepository repository;
    private final EventoRepository eventoRepository;

    public LocalService(LocalRepository repository, EventoRepository eventoRepository) {
        this.repository = repository;
        this.eventoRepository = eventoRepository;
    }

    @Transactional
    public LocalResponse cadastrar(LocalRequest request) {
        String nome = request.nome().trim();
        String cidade = request.cidade().trim();

        if (repository.existsByNomeIgnoreCaseAndCidadeIgnoreCase(nome, cidade)) {
            throw new BusinessException("Ja existe um local com o mesmo nome e cidade");
        }

        Local local = new Local();
        local.setNome(nome);
        local.setCidade(cidade);
        local.setEndereco(request.endereco().trim());
        local.setCapacidadeMaxima(request.capacidadeMaxima());

        return toResponseDTO(repository.save(local));
    }

    @Transactional(readOnly = true)
    public List<LocalResponse> listar() {
        return repository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public LocalResponse buscarPorId(Long id) {
        return toResponseDTO(buscarLocal(id));
    }

    @Transactional
    public LocalResponse atualizar(Long id, LocalRequest request) {
        Local existente = buscarLocal(id);
        String nome = request.nome().trim();
        String cidade = request.cidade().trim();

        if (repository.existsByNomeIgnoreCaseAndCidadeIgnoreCaseAndIdLocalNot(
                nome,
                cidade,
                id
        )) {
            throw new BusinessException("Ja existe um local com o mesmo nome e cidade");
        }

        validarCapacidadeComEventos(existente, request.capacidadeMaxima());

        existente.setNome(nome);
        existente.setCidade(cidade);
        existente.setEndereco(request.endereco().trim());
        existente.setCapacidadeMaxima(request.capacidadeMaxima());

        return toResponseDTO(repository.save(existente));
    }

    @Transactional
    public void excluir(Long id) {
        Local local = buscarLocal(id);

        if (eventoRepository.existsByLocal(local)) {
            throw new BusinessException(
                    "Nao e possivel excluir um local que possui eventos vinculados"
            );
        }

        repository.delete(local);
    }

    private void validarCapacidadeComEventos(Local local, Integer novaCapacidade) {
        if (eventoRepository.existsByLocal(local)) {
            long eventosComLimiteMaior = local.getEventos()
                    .stream()
                    .filter(evento -> evento.getLimiteParticipantes() > novaCapacidade)
                    .count();

            if (eventosComLimiteMaior > 0) {
                throw new BusinessException(
                        "A nova capacidade e inferior ao limite de participantes de eventos vinculados"
                );
            }
        }
    }

    private Local buscarLocal(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Local nao encontrado"));
    }

    private LocalResponse toResponseDTO(Local local) {
        return new LocalResponse(
                local.getIdLocal(),
                local.getNome(),
                local.getCidade(),
                local.getEndereco(),
                local.getCapacidadeMaxima()
        );
    }
}
