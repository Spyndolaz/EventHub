package com.example.eventhub.model;

import com.example.eventhub.status.MotivoFechamento;
import com.example.eventhub.status.StatusEvento;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(
        name = "evento",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_evento_local_data_horario",
                columnNames = {"local_id", "data", "horario"}
        )
)
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEvento;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 1000)
    private String descricao;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false)
    private LocalTime horario;

    @Column(name = "limite_participantes", nullable = false)
    private Integer limiteParticipantes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusEvento status;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_fechamento", length = 20)
    private MotivoFechamento motivoFechamento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    @OneToMany(mappedBy = "evento", fetch = FetchType.LAZY)
    private List<Inscricao> inscricoes = new ArrayList<>();

    public boolean isAberto() {
        return status == StatusEvento.ABERTO;
    }

    public boolean isCancelado() {
        return status == StatusEvento.CANCELADO;
    }

    public boolean isFechadoPorLotacao() {
        return status == StatusEvento.FECHADO && motivoFechamento == MotivoFechamento.LOTACAO;
    }

    /**
     * Fecha o evento por lotacao quando todas as vagas forem preenchidas e
     * reabre somente quando o fechamento anterior tambem foi por lotacao.
     * Fechamentos manuais e cancelamentos nunca sao alterados por este metodo.
     */
    public void sincronizarLotacao(long inscricoesAtivas) {
        int limite = limiteParticipantes == null ? 0 : limiteParticipantes;

        if (isAberto() && inscricoesAtivas >= limite) {
            status = StatusEvento.FECHADO;
            motivoFechamento = MotivoFechamento.LOTACAO;
        } else if (isFechadoPorLotacao() && inscricoesAtivas < limite) {
            status = StatusEvento.ABERTO;
            motivoFechamento = null;
        }
    }
}
