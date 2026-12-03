package com.example.eventhub.service;

import com.example.eventhub.dto.categoria.CategoriaRequest;
import com.example.eventhub.dto.categoria.CategoriaResponse;
import com.example.eventhub.exception.BusinessException;
import com.example.eventhub.exception.ResourceNotFoundException;
import com.example.eventhub.mapper.EventHubMapper;
import com.example.eventhub.model.Categoria;
import com.example.eventhub.repository.CategoriaRepository;
import com.example.eventhub.repository.EventoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;
    private final EventoRepository eventoRepository;
    private final EventHubMapper mapper;

    public CategoriaService(
            CategoriaRepository repository,
            EventoRepository eventoRepository,
            EventHubMapper mapper
    ) {
        this.repository = repository;
        this.eventoRepository = eventoRepository;
        this.mapper = mapper;
    }

    @Transactional
    public CategoriaResponse cadastrar(CategoriaRequest request) {
        String nome = request.nome().trim();

        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new BusinessException("Ja existe uma categoria com o nome informado");
        }

        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        categoria.setDescricao(request.descricao());

        return toResponseDTO(repository.save(categoria));
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return repository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscarPorId(Long id) {
        return toResponseDTO(buscarCategoria(id));
    }

    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest request) {
        Categoria existente = buscarCategoria(id);
        String nome = request.nome().trim();

        if (repository.existsByNomeIgnoreCaseAndIdCategoriaNot(nome, id)) {
            throw new BusinessException("Ja existe uma categoria com o nome informado");
        }

        existente.setNome(nome);
        existente.setDescricao(request.descricao());

        return toResponseDTO(repository.save(existente));
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarCategoria(id);

        if (eventoRepository.existsByCategoria(categoria)) {
            throw new BusinessException(
                    "Nao e possivel excluir uma categoria que possui eventos vinculados"
            );
        }

        repository.delete(categoria);
    }

    private Categoria buscarCategoria(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria nao encontrada"));
    }

    private CategoriaResponse toResponseDTO(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getIdCategoria(),
                categoria.getNome(),
                categoria.getDescricao()
        );
    }
}
