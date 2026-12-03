package com.example.eventhub.service;

import com.example.eventhub.dto.participante.ParticipanteRequest;
import com.example.eventhub.dto.participante.ParticipanteResponse;
import com.example.eventhub.exception.BusinessException;
import com.example.eventhub.exception.ResourceNotFoundException;
import com.example.eventhub.model.Participante;
import com.example.eventhub.repository.InscricaoRepository;
import com.example.eventhub.repository.ParticipanteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ParticipanteService {

    private final ParticipanteRepository repository;
    private final InscricaoRepository inscricaoRepository;

    public ParticipanteService(
            ParticipanteRepository repository,
            InscricaoRepository inscricaoRepository
    ) {
        this.repository = repository;
        this.inscricaoRepository = inscricaoRepository;
    }

    @Transactional
    public ParticipanteResponse cadastrar(ParticipanteRequest request) {
        String cpf = normalizarCpf(request.cpf());
        String email = normalizarEmail(request.email());

        validarDuplicidade(cpf, email, null);

        Participante participante = new Participante();
        participante.setNome(request.nome().trim());
        participante.setCpf(cpf);
        participante.setEmail(email);
        participante.setTelefone(normalizarTelefone(request.telefone()));

        return toResponseDTO(repository.save(participante));
    }

    @Transactional(readOnly = true)
    public List<ParticipanteResponse> listar() {
        return repository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ParticipanteResponse buscarPorId(Long id) {
        return toResponseDTO(buscarParticipante(id));
    }

    @Transactional
    public ParticipanteResponse atualizar(Long id, ParticipanteRequest request) {
        Participante existente = buscarParticipante(id);
        String cpf = normalizarCpf(request.cpf());
        String email = normalizarEmail(request.email());

        validarDuplicidade(cpf, email, id);

        existente.setNome(request.nome().trim());
        existente.setCpf(cpf);
        existente.setEmail(email);
        existente.setTelefone(normalizarTelefone(request.telefone()));

        return toResponseDTO(repository.save(existente));
    }

    @Transactional
    public void excluir(Long id) {
        Participante participante = buscarParticipante(id);

        if (inscricaoRepository.existsByParticipante(participante)) {
            throw new BusinessException(
                    "Nao e possivel excluir um participante que possui inscricoes"
            );
        }

        repository.delete(participante);
    }

    @Transactional(readOnly = true)
    public List<ParticipanteResponse> buscarPorNomeParticipante(String nome) {
        return repository.findByNomeContainingIgnoreCase(nome)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ParticipanteResponse> buscarPorCpf(String cpf) {
        return repository.findByCpfContainingIgnoreCase(normalizarCpf(cpf))
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ParticipanteResponse> buscarPorEmail(String email) {
        return repository.findByEmailContainingIgnoreCase(email.trim().toLowerCase())
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private void validarDuplicidade(String cpf, String email, Long idAtual) {
        boolean cpfDuplicado = idAtual == null
                ? repository.existsByCpf(cpf)
                : repository.existsByCpfAndIdParticipanteNot(cpf, idAtual);

        if (cpfDuplicado) {
            throw new BusinessException("Ja existe um participante cadastrado com este CPF");
        }

        boolean emailDuplicado = idAtual == null
                ? repository.existsByEmailIgnoreCase(email)
                : repository.existsByEmailIgnoreCaseAndIdParticipanteNot(email, idAtual);

        if (emailDuplicado) {
            throw new BusinessException("Ja existe um participante cadastrado com este e-mail");
        }
    }

    private Participante buscarParticipante(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participante nao encontrado"));
    }

    private String normalizarCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String normalizarTelefone(String telefone) {
        return telefone.replaceAll("\\D", "");
    }

    private ParticipanteResponse toResponseDTO(Participante participante) {
        return new ParticipanteResponse(
                participante.getIdParticipante(),
                participante.getNome(),
                participante.getCpf(),
                participante.getEmail(),
                participante.getTelefone()
        );
    }
}
