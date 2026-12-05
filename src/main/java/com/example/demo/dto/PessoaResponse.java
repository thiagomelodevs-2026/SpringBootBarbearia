package com.example.demo.dto;

import com.example.demo.entity.Pessoa;

public record PessoaResponse(Long id, String nome, String email, String telefone, String resumo) {
    public static PessoaResponse from(Pessoa pessoa) {
        return new PessoaResponse(pessoa.getId(), pessoa.getNome(), pessoa.getEmail(),
                pessoa.getTelefone(), pessoa.getResumo());
    }
}
