package com.example.demo.repository;

import java.util.List;

import com.example.demo.entity.Vaga;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface VagaRepository extends JpaRepository<Vaga, Long> {
    boolean existsByTituloIgnoreCaseAndEmpresa_Id(String titulo, Long empresaId);

    Page<Vaga> findByTituloContainingIgnoreCaseOrDescricaoContainingIgnoreCaseOrAreaContainingIgnoreCase(
            String titulo, String descricao, String area, Pageable pageable);

    long countByAceitaInicianteTrue();

    @Query("select v.empresa.nome as nome, count(v) as total from Vaga v group by v.empresa.nome order by v.empresa.nome")
    List<VagasPorEmpresa> contarPorEmpresa();

    interface VagasPorEmpresa {
        String getNome();

        long getTotal();
    }
}
