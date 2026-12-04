package com.example.demo.service;

import java.util.Locale;

import com.example.demo.entity.Candidatura;
import com.example.demo.repository.CandidaturaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidaturaService {

    private final CandidaturaRepository candidaturaRepository;

    public CandidaturaService(CandidaturaRepository candidaturaRepository) {
        this.candidaturaRepository = candidaturaRepository;
    }

    @Transactional
    public Candidatura cadastrar(String nome, String email, String mensagem) {
        String normalizedName = nome == null ? "" : nome.trim();
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        String normalizedMessage = mensagem == null ? "" : mensagem.trim();
        if (normalizedName.isBlank() || normalizedName.length() > 120
                || !normalizedEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || normalizedEmail.length() > 320
                || normalizedMessage.isBlank() || normalizedMessage.length() > 3000) {
            throw new IllegalArgumentException("Informe nome, e-mail e mensagem válidos.");
        }
        return candidaturaRepository.save(
                new Candidatura(normalizedName, normalizedEmail, normalizedMessage));
    }
}
