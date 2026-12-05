package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.Candidatura;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {
    boolean existsByPessoa_IdAndVaga_Id(Long pessoaId, Long vagaId);

    java.util.Optional<Candidatura> findByPessoa_IdAndVaga_Id(Long pessoaId, Long vagaId);
}
