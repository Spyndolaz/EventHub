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
@Table(name = "local")
public class Local {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLocal;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 100)
    private String cidade;

    @Column(nullable = false, length = 255)
    private String endereco;

    @Column(name = "capacidade_maxima", nullable = false)
    private Integer capacidadeMaxima;

    @OneToMany(mappedBy = "local", fetch = FetchType.LAZY)
    private List<Evento> eventos = new ArrayList<>();
}
