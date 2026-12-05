package com.example.demo.controller;

import java.time.LocalDateTime;
import com.example.demo.entity.Agendamento;
import com.example.demo.entity.AgendamentoStatus;

public record AgendamentoView(
        Long id,
        String codigo,
        String clienteNome,
        String clienteEmail,
        Long barbeiroId,
        String barbeiroNome,
        Long servicoId,
        String servicoNome,
        LocalDateTime dataHora,
        AgendamentoStatus status) {

    public static AgendamentoView from(Agendamento agendamento) {
        return new AgendamentoView(
                agendamento.getId(),
                agendamento.getCodigo(),
                agendamento.getCliente().getNome(),
                agendamento.getCliente().getEmail(),
                agendamento.getBarbeiro().getId(),
                agendamento.getBarbeiro().getNome(),
                agendamento.getServico().getId(),
                agendamento.getServico().getNome(),
                agendamento.getDataHora(),
                agendamento.getStatus());
    }
}
