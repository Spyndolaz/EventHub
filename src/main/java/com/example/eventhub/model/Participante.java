package com.example.eventhub.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(
        name = "participante",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_participante_cpf", columnNames = "cpf"),
                @UniqueConstraint(name = "uk_participante_email", columnNames = "email")
        }
)
public class Participante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idParticipante;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 14)
    private String cpf;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 20)
    private String telefone;

    @OneToMany(mappedBy = "participante", fetch = FetchType.LAZY)
    private List<Inscricao> inscricoes = new ArrayList<>();
}
