package com.example.demo.service;

import java.util.List;

import com.example.demo.entity.Servico;
import com.example.demo.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicoService {

    private final ServicoRepository servicoRepository;

    public ServicoService(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    @Transactional(readOnly = true)
    public List<Servico> listarAtivos() {
        return servicoRepository.findByAtivoTrueOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Servico buscarAtivo(Long id) {
        return servicoRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("Serviço indisponível."));
    }

    @Transactional
    public Servico cadastrar(String nome, String descricao) {
        String normalizedName = nome == null ? "" : nome.trim();
        String normalizedDescription = descricao == null ? "" : descricao.trim();
        if (normalizedName.isBlank() || normalizedName.length() > 100
                || normalizedDescription.isBlank() || normalizedDescription.length() > 500) {
            throw new IllegalArgumentException("Informe um nome e uma descrição válidos para o serviço.");
        }
        if (servicoRepository.existsByNomeIgnoreCase(normalizedName)) {
            throw new IllegalArgumentException("Já existe um serviço com esse nome.");
        }
        return servicoRepository.save(new Servico(normalizedName, normalizedDescription));
    }
}
