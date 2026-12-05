package com.example.demo.security;

import java.util.Locale;

import com.example.demo.entity.Cliente;
import com.example.demo.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AplicacaoUserDetailsService implements UserDetailsService {

    private final ClienteRepository clienteRepository;
    private final String adminUsername;
    private final String adminPasswordHash;

    public AplicacaoUserDetailsService(
            ClienteRepository clienteRepository,
            @Value("${app.admin.username:}") String adminUsername,
            @Value("${app.admin.password-hash:}") String adminPasswordHash) {
        this.clienteRepository = clienteRepository;
        this.adminUsername = adminUsername == null ? "" : adminUsername.trim();
        this.adminPasswordHash = adminPasswordHash == null ? "" : adminPasswordHash.trim();
        if (!this.adminUsername.isBlank() && !this.adminPasswordHash.isBlank()
                && !this.adminPasswordHash.matches("^\\$2[aby]\\$.{56}$")) {
            throw new IllegalStateException("app.admin.password-hash deve conter um hash BCrypt válido.");
        }
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String normalizedUsername = username == null ? "" : username.trim();
        if (!adminUsername.isBlank() && !adminPasswordHash.isBlank()
                && adminUsername.equals(normalizedUsername)) {
            return User.withUsername(adminUsername)
                    .password(adminPasswordHash)
                    .roles("ADMIN")
                    .build();
        }

        Cliente cliente = clienteRepository.findByEmailIgnoreCase(normalizedUsername.toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UsernameNotFoundException("Usuário ou senha inválidos."));
        return User.withUsername(cliente.getEmail())
                .password(cliente.getSenhaHash())
                .roles("CLIENTE")
                .build();
    }
}
