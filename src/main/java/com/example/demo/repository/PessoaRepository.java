package com.example.demo.repository;

import java.util.Optional;

import com.example.demo.entity.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PessoaRepository extends JpaRepository<Pessoa, Long> {
    boolean existsByEmailIgnoreCase(String email);

    Optional<Pessoa> findByEmailIgnoreCase(String email);
}
