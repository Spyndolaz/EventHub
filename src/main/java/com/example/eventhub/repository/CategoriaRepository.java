package com.example.eventhub.repository;

import com.example.eventhub.model.Categoria;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdCategoriaNot(String nome, Long idCategoria);

    @Query("""
            select c
            from Categoria c
            left join c.eventos e
            group by c
            order by count(e) desc, c.idCategoria asc
            """)
    List<Categoria> findMaisUtilizadas(Pageable pageable);
}
