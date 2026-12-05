package com.example.demo.dto;

import java.util.List;

public record VagaRequest(
        String titulo,
        String descricao,
        String area,
        String senioridade,
        String local,
        boolean aceitaIniciante,
        Long empresaId,
        List<String> tecnologias) {
}
