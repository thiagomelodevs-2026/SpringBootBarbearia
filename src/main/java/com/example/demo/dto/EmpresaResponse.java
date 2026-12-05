package com.example.demo.dto;

import com.example.demo.entity.Empresa;

public record EmpresaResponse(Long id, String nome, String slug, String descricao) {
    public static EmpresaResponse from(Empresa empresa) {
        return new EmpresaResponse(empresa.getId(), empresa.getNome(), empresa.getSlug(),
                empresa.getDescricao());
    }
}
