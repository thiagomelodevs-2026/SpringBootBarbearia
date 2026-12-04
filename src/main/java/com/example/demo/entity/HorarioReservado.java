package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "horarios_reservados", uniqueConstraints = {
        @UniqueConstraint(name = "uk_horario_barbeiro_data", columnNames = {"barbeiro_id", "data_hora"})
})
@Getter
@Setter
@NoArgsConstructor
public class HorarioReservado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "barbeiro_id", nullable = false)
    private Barbeiro barbeiro;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agendamento_id", nullable = false, unique = true)
    private Agendamento agendamento;

    public HorarioReservado(Agendamento agendamento) {
        this.agendamento = agendamento;
        this.barbeiro = agendamento.getBarbeiro();
        this.dataHora = agendamento.getDataHora();
    }
}
