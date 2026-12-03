package com.example.eventhub.repository;

import com.example.eventhub.model.Evento;
import com.example.eventhub.model.Inscricao;
import com.example.eventhub.model.Participante;
import com.example.eventhub.status.StatusInscricao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    @Override
    @EntityGraph(attributePaths = {"participante", "evento"})
    @Query("select i from Inscricao i")
    List<Inscricao> findAll();

    @EntityGraph(attributePaths = {"participante", "evento"})
    @Query("select i from Inscricao i where i.idInscricao = :id")
    Optional<Inscricao> findByIdComRelacionamentos(@Param("id") Long id);

    Optional<Inscricao> findByParticipanteAndEvento(Participante participante, Evento evento);

    boolean existsByParticipanteAndEvento(Participante participante, Evento evento);

    boolean existsByParticipanteAndEventoAndStatus(
            Participante participante,
            Evento evento,
            StatusInscricao status
    );

    long countByEventoAndStatus(Evento evento, StatusInscricao status);

    long countByStatus(StatusInscricao status);

    boolean existsByEvento(Evento evento);

    boolean existsByParticipante(Participante participante);

    @EntityGraph(attributePaths = {"participante", "evento"})
    List<Inscricao> findByEvento(Evento evento);

    @EntityGraph(attributePaths = {"participante", "evento"})
    List<Inscricao> findByParticipante(Participante participante);

    @EntityGraph(attributePaths = {"participante", "evento"})
    List<Inscricao> findByStatus(StatusInscricao status);

    @Query("""
            select i.evento.idEvento, count(i)
            from Inscricao i
            where i.status = :status
            group by i.evento.idEvento
            """)
    List<Object[]> countInscricoesAtivasPorEvento(@Param("status") StatusInscricao status);

    @Query("""
            select i.evento.idEvento, i.evento.nome, count(i)
            from Inscricao i
            where i.status = :status
            group by i.evento.idEvento, i.evento.nome
            order by count(i) desc, i.evento.nome asc
            """)
    List<Object[]> participantesPorEvento(@Param("status") StatusInscricao status);

    @Query("""
            select year(i.dataInscricao), month(i.dataInscricao), count(i),
                   sum(case when i.status = :ativa then 1 else 0 end)
            from Inscricao i
            group by year(i.dataInscricao), month(i.dataInscricao)
            order by year(i.dataInscricao) asc, month(i.dataInscricao) asc
            """)
    List<Object[]> inscricoesPorMes(@Param("ativa") StatusInscricao ativa);
}
