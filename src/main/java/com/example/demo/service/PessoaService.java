package com.example.demo.service;

import java.util.List;
import java.util.Locale;

import com.example.demo.dto.PessoaRequest;
import com.example.demo.entity.Pessoa;
import com.example.demo.repository.PessoaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PessoaService {

    private final PessoaRepository repository;

    public PessoaService(PessoaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Pessoa> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Pessoa buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Pessoa não encontrada."));
    }

    @Transactional
    public Pessoa cadastrar(PessoaRequest dados) {
        validar(dados);
        String email = normalizarEmail(dados.email());
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Já existe uma pessoa com esse e-mail.");
        }
        return repository.save(criar(dados, email));
    }

    @Transactional
    public Pessoa atualizar(Long id, PessoaRequest dados) {
        validar(dados);
        Pessoa pessoa = buscar(id);
        String email = normalizarEmail(dados.email());
        repository.findByEmailIgnoreCase(email).filter(existente -> !existente.getId().equals(id))
                .ifPresent(existente -> {
                    throw new IllegalArgumentException("Já existe uma pessoa com esse e-mail.");
                });
        Pessoa atualizada = criar(dados, email);
        pessoa.setNome(atualizada.getNome());
        pessoa.setEmail(atualizada.getEmail());
        pessoa.setTelefone(atualizada.getTelefone());
        pessoa.setResumo(atualizada.getResumo());
        return repository.save(pessoa);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    private Pessoa criar(PessoaRequest dados, String email) {
        return new Pessoa(dados.nome().trim(), email, dados.telefone().trim(), dados.resumo().trim());
    }

    private void validar(PessoaRequest dados) {
        if (dados == null || vazio(dados.nome()) || dados.nome().trim().length() > 120
                || vazio(dados.email()) || dados.email().trim().length() > 320
                || !dados.email().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || vazio(dados.telefone()) || dados.telefone().trim().length() > 40
                || vazio(dados.resumo()) || dados.resumo().trim().length() > 1000) {
            throw new IllegalArgumentException("Informe nome, e-mail, telefone e resumo válidos.");
        }
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
