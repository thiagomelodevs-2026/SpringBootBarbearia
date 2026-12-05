package com.example.demo.dto;

public record CandidaturaLoteItem(
        String nome,
        String email,
        String telefone,
        String resumo,
        Long vagaId,
        String mensagem) {
}
