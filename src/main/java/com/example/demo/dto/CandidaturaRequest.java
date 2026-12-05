package com.example.demo.dto;

import com.example.demo.entity.CandidaturaStatus;

public record CandidaturaRequest(
        Long pessoaId,
        Long vagaId,
        String mensagem,
        CandidaturaStatus status) {
}
