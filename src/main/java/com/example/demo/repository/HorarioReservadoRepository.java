package com.example.demo.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.HorarioReservado;

public interface HorarioReservadoRepository extends JpaRepository<HorarioReservado, Long> {
    boolean existsByBarbeiro_IdAndDataHora(Long barbeiroId, LocalDateTime dataHora);

    void deleteByAgendamento_Id(Long agendamentoId);
}
