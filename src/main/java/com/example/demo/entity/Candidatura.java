package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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

    public Candidatura(String nome, String email, String mensagem) {
        this.nome = nome;
        this.email = email;
        this.mensagem = mensagem;
    }

    @PrePersist
    void definirDataEnvio() {
        if (enviadaEm == null) {
            enviadaEm = LocalDateTime.now();
        }
    }
}
