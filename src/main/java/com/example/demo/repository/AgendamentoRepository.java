package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.example.demo.entity.Agendamento;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long>,
        JpaSpecificationExecutor<Agendamento> {
    Optional<Agendamento> findByCodigoAndCliente_EmailIgnoreCase(String codigo, String email);

    Optional<Agendamento> findByIdAndCliente_EmailIgnoreCase(Long id, String email);
}
