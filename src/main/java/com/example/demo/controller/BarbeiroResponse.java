package com.example.demo.controller;

import com.example.demo.entity.Barbeiro;

public record BarbeiroResponse(
        Long id,
        String nome,
        String foto) {

    public static BarbeiroResponse from(Barbeiro barbeiro) {
        return new BarbeiroResponse(
                barbeiro.getId(),
                barbeiro.getNome(),
                barbeiro.getFoto());
    }
}
