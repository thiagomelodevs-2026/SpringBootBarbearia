package com.example.demo.service;

import java.util.List;
import java.util.Locale;

import com.example.demo.dto.EmpresaRequest;
import com.example.demo.entity.Empresa;
import com.example.demo.repository.EmpresaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmpresaService {

    private final EmpresaRepository repository;

    public EmpresaService(EmpresaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Empresa> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Empresa buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Empresa não encontrada."));
    }

    @Transactional(readOnly = true)
    public Empresa buscarPorSlug(String slug) {
        return repository.findBySlugIgnoreCase(slug)
                .orElseThrow(() -> new EntityNotFoundException("Empresa não encontrada."));
    }

    @Transactional
    public Empresa cadastrar(EmpresaRequest dados) {
        validar(dados);
        String slug = normalizarSlug(dados.slug());
        if (repository.existsBySlugIgnoreCase(slug)) {
            throw new IllegalArgumentException("Já existe uma empresa com esse slug.");
        }
        return repository.save(new Empresa(dados.nome().trim(), slug, dados.descricao().trim()));
    }

    @Transactional
    public Empresa atualizar(Long id, EmpresaRequest dados) {
        validar(dados);
        Empresa empresa = buscar(id);
        String slug = normalizarSlug(dados.slug());
        repository.findBySlugIgnoreCase(slug).filter(existente -> !existente.getId().equals(id))
                .ifPresent(existente -> {
                    throw new IllegalArgumentException("Já existe uma empresa com esse slug.");
                });
        empresa.setNome(dados.nome().trim());
        empresa.setSlug(slug);
        empresa.setDescricao(dados.descricao().trim());
        return repository.save(empresa);
    }

    @Transactional
    public void excluir(Long id) {
        Empresa empresa = buscar(id);
        repository.delete(empresa);
    }

    private void validar(EmpresaRequest dados) {
        if (dados == null || vazio(dados.nome()) || dados.nome().trim().length() > 120
                || vazio(dados.slug()) || dados.slug().trim().length() > 80
                || vazio(dados.descricao()) || dados.descricao().trim().length() > 500) {
            throw new IllegalArgumentException("Informe nome, slug e descrição válidos para a empresa.");
        }
        if (!normalizarSlug(dados.slug()).matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw new IllegalArgumentException("O slug deve conter letras minúsculas, números e hífens.");
        }
    }

    private String normalizarSlug(String slug) {
        return slug == null ? "" : slug.trim().toLowerCase(Locale.ROOT);
    }

    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
