package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.Candidatura;
import com.example.demo.entity.CandidaturaStatus;

public record CandidaturaResponse(
        Long id,
        Long pessoaId,
        String pessoaNome,
        String pessoaEmail,
        Long vagaId,
        String vagaTitulo,
        String mensagem,
        CandidaturaStatus status,
        LocalDateTime enviadaEm) {

    public static CandidaturaResponse from(Candidatura candidatura) {
        return new CandidaturaResponse(
                candidatura.getId(),
                candidatura.getPessoa() == null ? null : candidatura.getPessoa().getId(),
                candidatura.getPessoa() == null ? candidatura.getNome() : candidatura.getPessoa().getNome(),
                candidatura.getPessoa() == null ? candidatura.getEmail() : candidatura.getPessoa().getEmail(),
                candidatura.getVaga() == null ? null : candidatura.getVaga().getId(),
                candidatura.getVaga() == null ? null : candidatura.getVaga().getTitulo(),
                candidatura.getMensagem(),
                candidatura.getStatus(),
                candidatura.getEnviadaEm());
    }
}
