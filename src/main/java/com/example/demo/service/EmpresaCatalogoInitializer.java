package com.example.demo.service;

import com.example.demo.entity.Empresa;
import com.example.demo.entity.Vaga;
import com.example.demo.repository.EmpresaRepository;
import com.example.demo.repository.VagaRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class EmpresaCatalogoInitializer implements ApplicationRunner {

    private final EmpresaRepository repository;
    private final VagaRepository vagaRepository;

    public EmpresaCatalogoInitializer(EmpresaRepository repository, VagaRepository vagaRepository) {
        this.repository = repository;
        this.vagaRepository = vagaRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        Empresa barbearia = repository.findBySlugIgnoreCase("barbearia")
                .orElseGet(() -> repository.save(new Empresa("Barbearia", "barbearia",
                        "Barbearia e oportunidades de trabalho da equipe.")));
        if (!vagaRepository.existsByTituloIgnoreCaseAndEmpresa_Id("Barbeiro", barbearia.getId())) {
            vagaRepository.save(new Vaga(
                    "Barbeiro",
                    "Atendimento, cortes e cuidados com barba.",
                    "Barbearia",
                    "JUNIOR",
                    "A combinar",
                    true,
                    barbearia,
                    java.util.List.of("Corte", "Barba")));
        }
    }
}
