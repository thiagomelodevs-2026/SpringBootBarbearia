package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "candidaturas")
@Getter
@Setter
@NoArgsConstructor
public class Candidatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(nullable = false, length = 3000)
    private String mensagem;

    @Column(nullable = false)
    private LocalDateTime enviadaEm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pessoa_id")
    private Pessoa pessoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vaga_id")
    private Vaga vaga;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CandidaturaStatus status = CandidaturaStatus.RECEBIDA;

    public Candidatura(String nome, String email, String mensagem) {
        this.nome = nome;
        this.email = email;
        this.mensagem = mensagem;
    }

    public Candidatura(Pessoa pessoa, Vaga vaga, String mensagem, CandidaturaStatus status) {
        this.pessoa = pessoa;
        this.vaga = vaga;
        this.nome = pessoa.getNome();
        this.email = pessoa.getEmail();
        this.mensagem = mensagem;
        this.status = status;
    }

    @PrePersist
    void definirDataEnvio() {
        if (enviadaEm == null) {
            enviadaEm = LocalDateTime.now();
        }
    }
}
