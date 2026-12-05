package com.example.demo.dto;

import java.util.List;

public record VagasEstatisticas(long total, long aceitamIniciantes, List<EmpresaContagem> porEmpresa) {
    public record EmpresaContagem(String empresa, long total) {
    }
}
