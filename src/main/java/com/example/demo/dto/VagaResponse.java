package com.example.demo.dto;

import java.util.List;

import com.example.demo.entity.Vaga;

public record VagaResponse(
        Long id,
        String titulo,
        String descricao,
        String area,
        String senioridade,
        String local,
        boolean aceitaIniciante,
        Long empresaId,
        String empresaNome,
        List<String> tecnologias) {

    public static VagaResponse from(Vaga vaga) {
        return new VagaResponse(vaga.getId(), vaga.getTitulo(), vaga.getDescricao(), vaga.getArea(),
                vaga.getSenioridade(), vaga.getLocal(), vaga.isAceitaIniciante(),
                vaga.getEmpresa().getId(), vaga.getEmpresa().getNome(),
                List.copyOf(vaga.getTecnologias()));
    }
}
