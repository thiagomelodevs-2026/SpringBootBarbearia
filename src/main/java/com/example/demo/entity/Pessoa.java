package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pessoas")
@Getter
@Setter
@NoArgsConstructor
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 320)
    private String email;

    @Column(nullable = false, length = 40)
    private String telefone;

    @Column(nullable = false, length = 1000)
    private String resumo;

    public Pessoa(String nome, String email, String telefone, String resumo) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.resumo = resumo;
    }
}
