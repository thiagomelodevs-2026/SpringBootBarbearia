package com.example.demo.service;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

import com.example.demo.entity.Cliente;
import com.example.demo.repository.ClienteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(ClienteRepository clienteRepository, PasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Cliente cadastrar(String nome, String email, String telefone, String senha) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        String normalizedName = nome == null ? "" : nome.trim();
        String normalizedPhone = telefone == null ? "" : telefone.trim();
        if (normalizedName.isBlank() || normalizedName.length() > 120
                || !normalizedEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || normalizedEmail.length() > 320
                || normalizedPhone.isBlank() || normalizedPhone.length() > 40
                || senha == null || senha.length() < 8
                || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Confira os dados e use uma senha com pelo menos 8 caracteres.");
        }
        if (clienteRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com esse e-mail.");
        }
        return clienteRepository.save(new Cliente(
                normalizedName, normalizedEmail, normalizedPhone, passwordEncoder.encode(senha)));
    }
}
