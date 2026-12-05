package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.entity.Servico;
import com.example.demo.repository.ServicoRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ServicoCatalogoInitializer implements ApplicationRunner {

    private final ServicoRepository servicoRepository;

    public ServicoCatalogoInitializer(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<Servico> servicosIniciais = List.of(
                new Servico("Corte masculino", "Modelo personalizado e acabamento profissional."),
                new Servico("Barba", "Desenho, alinhamento e cuidados completos."),
                new Servico("Cabelo e barba", "Combinação completa para um visual renovado."));
        List<Servico> novosServicos = new ArrayList<>();
        for (Servico servico : servicosIniciais) {
            if (!servicoRepository.existsByNomeIgnoreCase(servico.getNome())) {
                novosServicos.add(servico);
            }
        }
        servicoRepository.saveAll(novosServicos);
    }
}
