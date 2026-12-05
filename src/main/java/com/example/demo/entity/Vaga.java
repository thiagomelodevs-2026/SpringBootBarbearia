package com.example.demo.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vagas")
@Getter
@Setter
@NoArgsConstructor
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 3000)
    private String descricao;

    @Column(nullable = false, length = 80)
    private String area;

    @Column(nullable = false, length = 40)
    private String senioridade;

    @Column(name = "localidade", nullable = false, length = 120)
    private String local;

    @Column(name = "aceita_iniciante", nullable = false)
    private boolean aceitaIniciante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "vaga_tecnologias", joinColumns = @JoinColumn(name = "vaga_id"))
    @Column(name = "tecnologia", nullable = false, length = 80)
    @OrderColumn(name = "ordem")
    private List<String> tecnologias = new ArrayList<>();

    public Vaga(String titulo, String descricao, String area, String senioridade, String local,
                boolean aceitaIniciante, Empresa empresa, List<String> tecnologias) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.area = area;
        this.senioridade = senioridade;
        this.local = local;
        this.aceitaIniciante = aceitaIniciante;
        this.empresa = empresa;
        this.tecnologias = new ArrayList<>(tecnologias);
    }
}
