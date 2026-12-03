package com.example.eventhub.repository;

import com.example.eventhub.model.Categoria;
import com.example.eventhub.model.Evento;
import com.example.eventhub.model.Local;
import com.example.eventhub.status.StatusEvento;
import com.example.eventhub.status.StatusInscricao;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    @Override
    @EntityGraph(attributePaths = {"categoria", "local"})
    @Query("select e from Evento e")
    List<Evento> findAll();

    @EntityGraph(attributePaths = {"categoria", "local"})
    @Query("select e from Evento e where e.idEvento = :id")
    Optional<Evento> findByIdComRelacionamentos(@Param("id") Long id);

    @EntityGraph(attributePaths = {"categoria", "local"})
    List<Evento> findByNomeContainingIgnoreCase(String nome);

    @EntityGraph(attributePaths = {"categoria", "local"})
    List<Evento> findByCategoria(Categoria categoria);

    @EntityGraph(attributePaths = {"categoria", "local"})
    List<Evento> findByLocal(Local local);

    @EntityGraph(attributePaths = {"categoria", "local"})
    List<Evento> findByStatus(StatusEvento statusEvento);

    @EntityGraph(attributePaths = {"categoria", "local"})
    List<Evento> findByData(LocalDate data);

    @EntityGraph(attributePaths = {"categoria", "local"})
    List<Evento> findByDataAfter(LocalDate data);

    boolean existsByLocalAndDataAndHorario(Local local, LocalDate data, LocalTime horario);

    boolean existsByLocalAndDataAndHorarioAndIdEventoNot(
            Local local,
            LocalDate data,
            LocalTime horario,
            Long idEvento
    );

    boolean existsByLocal(Local local);

    boolean existsByCategoria(Categoria categoria);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Evento e where e.idEvento = :id")
    Optional<Evento> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select e.idEvento
            from Evento e
            left join e.inscricoes i on i.status = :status
            group by e.idEvento
            order by count(i) desc, e.idEvento asc
            """)
    List<Long> findIdsOrderByInscricoesAtivas(
            @Param("status") StatusInscricao status,
            Pageable pageable
    );

    @Query("""
            select e.idEvento, e.nome, count(i)
            from Evento e
            left join e.inscricoes i on i.status = :status
            group by e.idEvento, e.nome
            order by count(i) desc, e.nome asc
            """)
    List<Object[]> participantesPorEvento(@Param("status") StatusInscricao status);
}
