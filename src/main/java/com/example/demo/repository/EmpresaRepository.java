package com.example.demo.repository;

import java.util.Optional;

import com.example.demo.entity.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
    boolean existsBySlugIgnoreCase(String slug);

    Optional<Empresa> findBySlugIgnoreCase(String slug);
}
