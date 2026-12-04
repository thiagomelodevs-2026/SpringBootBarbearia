package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.Servico;

public interface ServicoRepository extends JpaRepository<Servico, Long> {
    List<Servico> findByAtivoTrueOrderByNomeAsc();

    Optional<Servico> findByIdAndAtivoTrue(Long id);

    boolean existsByNomeIgnoreCase(String nome);
}
