package com.example.demo.service;

import com.example.demo.controller.BarbeiroRequest;
import com.example.demo.entity.Barbeiro;
import com.example.demo.repository.BarbeiroRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BarbeiroService {

    private final BarbeiroRepository barbeiroRepository;
    private final PasswordEncoder passwordEncoder;

    public BarbeiroService(BarbeiroRepository barbeiroRepository, PasswordEncoder passwordEncoder) {
        this.barbeiroRepository = barbeiroRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Barbeiro> listar() {
        return barbeiroRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Barbeiro> buscarPorId(Long id) {
        return barbeiroRepository.findById(id);
    }

    @Transactional
    public Barbeiro cadastrar(BarbeiroRequest dados) {
        Barbeiro barbeiro = new Barbeiro(dados.nome(), dados.foto());
        barbeiro.setSenhaHash(passwordEncoder.encode(dados.senha()));
        return barbeiroRepository.save(barbeiro);
    }

    @Transactional
    public Optional<Barbeiro> atualizar(Long id, BarbeiroRequest dados) {
        return barbeiroRepository.findById(id)
                .map(barbeiro -> {
                    barbeiro.setNome(dados.nome());
                    barbeiro.setFoto(dados.foto());
                    if (dados.senha() != null && !dados.senha().isBlank()) {
                        barbeiro.setSenhaHash(passwordEncoder.encode(dados.senha()));
                    }
                    return barbeiroRepository.save(barbeiro);
                });
    }

    @Transactional
    public boolean excluir(Long id) {
        if (!barbeiroRepository.existsById(id)) {
            return false;
        }

        barbeiroRepository.deleteById(id);
        return true;
    }
}
