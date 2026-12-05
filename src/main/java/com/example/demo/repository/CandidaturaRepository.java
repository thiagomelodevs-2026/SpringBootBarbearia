package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.Candidatura;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {
}
