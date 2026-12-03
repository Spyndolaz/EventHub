package com.example.eventhub.service;

import com.example.eventhub.dto.categoria.CategoriaRequest;
import com.example.eventhub.dto.categoria.CategoriaResponse;
import com.example.eventhub.exception.BusinessException;
import com.example.eventhub.exception.ResourceNotFoundException;
import com.example.eventhub.mapper.EventHubMapper;
import com.example.eventhub.model.Categoria;
import com.example.eventhub.repository.CategoriaRepository;
import com.example.eventhub.repository.EventoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository repository;
    @Mock
    private EventoRepository eventoRepository;

    private CategoriaService service;

    @BeforeEach
    void setUp() {
        service = new CategoriaService(
                repository,
                eventoRepository,
                new EventHubMapper()
        );
    }

    @Test
    void deveCadastrarCategoria() {
        when(repository.existsByNomeIgnoreCase("Tecnologia")).thenReturn(false);
        when(repository.save(any(Categoria.class))).thenAnswer(invocation -> {
            Categoria categoria = invocation.getArgument(0);
            categoria.setIdCategoria(1L);
            return categoria;
        });

        CategoriaResponse response = service.cadastrar(
                new CategoriaRequest(" Tecnologia ", "Eventos de tecnologia")
        );

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Tecnologia");
    }

    @Test
    void deveRejeitarNomeDuplicado() {
        when(repository.existsByNomeIgnoreCase("Tecnologia")).thenReturn(true);

        assertThatThrownBy(() ->
                service.cadastrar(new CategoriaRequest("Tecnologia", null))
        ).isInstanceOf(BusinessException.class);
    }

    @Test
    void deveRetornarErroQuandoCategoriaNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void naoDeveExcluirCategoriaComEventos() {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1L);
        categoria.setNome("Tecnologia");

        when(repository.findById(1L)).thenReturn(Optional.of(categoria));
        when(eventoRepository.existsByCategoria(categoria)).thenReturn(true);

        assertThatThrownBy(() -> service.excluir(1L))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).delete(any());
    }
}
