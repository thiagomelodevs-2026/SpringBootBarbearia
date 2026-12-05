package com.example.demo.service;

import java.security.SecureRandom;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import com.example.demo.controller.AgendamentoView;
import com.example.demo.entity.Agendamento;
import com.example.demo.entity.AgendamentoStatus;
import com.example.demo.entity.Barbeiro;
import com.example.demo.entity.Cliente;
import com.example.demo.entity.HorarioReservado;
import com.example.demo.entity.Servico;
import com.example.demo.repository.AgendamentoRepository;
import com.example.demo.repository.BarbeiroRepository;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.HorarioReservadoRepository;
import com.example.demo.repository.ServicoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgendamentoService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AgendamentoRepository agendamentoRepository;
    private final HorarioReservadoRepository horarioReservadoRepository;
    private final ClienteRepository clienteRepository;
    private final BarbeiroRepository barbeiroRepository;
    private final ServicoRepository servicoRepository;

    public AgendamentoService(AgendamentoRepository agendamentoRepository,
                              HorarioReservadoRepository horarioReservadoRepository,
                              ClienteRepository clienteRepository,
                              BarbeiroRepository barbeiroRepository,
                              ServicoRepository servicoRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.horarioReservadoRepository = horarioReservadoRepository;
        this.clienteRepository = clienteRepository;
        this.barbeiroRepository = barbeiroRepository;
        this.servicoRepository = servicoRepository;
    }

    @Transactional
    public AgendamentoView cadastrar(String email, Long barbeiroId, Long servicoId, LocalDateTime dataHora) {
        validarDataHora(dataHora);
        Cliente cliente = clienteRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado."));
        Barbeiro barbeiro = barbeiroRepository.findById(barbeiroId)
                .orElseThrow(() -> new IllegalArgumentException("Barbeiro indisponível."));
        Servico servico = servicoRepository.findByIdAndAtivoTrue(servicoId)
                .orElseThrow(() -> new IllegalArgumentException("Serviço indisponível."));
        if (horarioReservadoRepository.existsByBarbeiro_IdAndDataHora(barbeiroId, dataHora)) {
            throw new IllegalArgumentException("Esse horário já está ocupado. Escolha outro.");
        }

        Agendamento agendamento = agendamentoRepository.saveAndFlush(
                new Agendamento(codigoConsulta(), cliente, barbeiro, servico, dataHora));
        horarioReservadoRepository.saveAndFlush(new HorarioReservado(agendamento));
        return AgendamentoView.from(agendamento);
    }

    @Transactional(readOnly = true)
    public AgendamentoView consultar(String codigo, String email) {
        if (codigo == null || codigo.isBlank()) {
            throw new EntityNotFoundException("Agendamento não encontrado.");
        }
        return agendamentoRepository.findByCodigoAndCliente_EmailIgnoreCase(codigo.trim(), email)
                .map(AgendamentoView::from)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado."));
    }

    @Transactional(readOnly = true)
    public AgendamentoView buscarCliente(Long id, String email) {
        return agendamentoRepository.findByIdAndCliente_EmailIgnoreCase(id, email)
                .map(AgendamentoView::from)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado."));
    }

    @Transactional
    public AgendamentoView cancelarCliente(Long id, String email) {
        Agendamento agendamento = agendamentoRepository.findByIdAndCliente_EmailIgnoreCase(id, email)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado."));
        return cancelar(agendamento);
    }

    @Transactional
    public AgendamentoView cancelarAdmin(Long id) {
        return cancelar(buscarEntidade(id));
    }

    @Transactional
    public AgendamentoView remarcarCliente(Long id, String email, LocalDateTime novaDataHora) {
        Agendamento agendamento = agendamentoRepository.findByIdAndCliente_EmailIgnoreCase(id, email)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado."));
        return atualizar(agendamento, agendamento.getBarbeiro().getId(),
                agendamento.getServico().getId(), novaDataHora);
    }

    @Transactional
    public AgendamentoView atualizarAdmin(Long id, Long barbeiroId, Long servicoId,
                                          LocalDateTime dataHora) {
        return atualizar(buscarEntidade(id), barbeiroId, servicoId, dataHora);
    }

    @Transactional(readOnly = true)
    public AgendamentoView buscarAdmin(Long id) {
        return AgendamentoView.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<AgendamentoView> listarAdmin(Long barbeiroId, LocalDate data, String periodo) {
        LocalDateTime inicio = null;
        LocalDateTime fim = null;
        if (data != null) {
            if ("SEMANA".equalsIgnoreCase(periodo)) {
                LocalDate segunda = data.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                inicio = segunda.atStartOfDay();
                fim = segunda.plusWeeks(1).atStartOfDay();
            } else if ("manha".equalsIgnoreCase(periodo)) {
                inicio = data.atTime(6, 0);
                fim = data.atTime(12, 0);
            } else if ("tarde".equalsIgnoreCase(periodo)) {
                inicio = data.atTime(12, 0);
                fim = data.atTime(18, 0);
            } else if ("noite".equalsIgnoreCase(periodo)) {
                inicio = data.atTime(18, 0);
                fim = data.plusDays(1).atStartOfDay();
            } else {
                inicio = data.atStartOfDay();
                fim = data.plusDays(1).atStartOfDay();
            }
        }

        LocalDateTime filtroInicio = inicio;
        LocalDateTime filtroFim = fim;
        Specification<Agendamento> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (barbeiroId != null) {
                predicates.add(criteriaBuilder.equal(root.get("barbeiro").get("id"), barbeiroId));
            }
            if (filtroInicio != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("dataHora"), filtroInicio));
                predicates.add(criteriaBuilder.lessThan(root.get("dataHora"), filtroFim));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        return agendamentoRepository.findAll(specification, Sort.by("dataHora"))
                .stream().map(AgendamentoView::from).toList();
    }

    private AgendamentoView cancelar(Agendamento agendamento) {
        if (agendamento.getStatus() == AgendamentoStatus.CANCELADO) {
            return AgendamentoView.from(agendamento);
        }
        horarioReservadoRepository.deleteByAgendamento_Id(agendamento.getId());
        horarioReservadoRepository.flush();
        agendamento.setStatus(AgendamentoStatus.CANCELADO);
        return AgendamentoView.from(agendamentoRepository.saveAndFlush(agendamento));
    }

    private AgendamentoView atualizar(Agendamento agendamento, Long barbeiroId, Long servicoId,
                                      LocalDateTime dataHora) {
        if (agendamento.getStatus() == AgendamentoStatus.CANCELADO) {
            throw new IllegalArgumentException("Agendamento cancelado não pode ser alterado.");
        }
        validarDataHora(dataHora);
        Barbeiro barbeiro = barbeiroRepository.findById(barbeiroId)
                .orElseThrow(() -> new IllegalArgumentException("Barbeiro indisponível."));
        Servico servico = servicoRepository.findByIdAndAtivoTrue(servicoId)
                .orElseThrow(() -> new IllegalArgumentException("Serviço indisponível."));

        boolean mesmoHorario = agendamento.getBarbeiro().getId().equals(barbeiroId)
                && agendamento.getDataHora().equals(dataHora);
        if (!mesmoHorario) {
            if (horarioReservadoRepository.existsByBarbeiro_IdAndDataHora(barbeiroId, dataHora)) {
                throw new IllegalArgumentException("Esse horário já está ocupado. Escolha outro.");
            }
            horarioReservadoRepository.deleteByAgendamento_Id(agendamento.getId());
            horarioReservadoRepository.flush();
        }
        agendamento.setBarbeiro(barbeiro);
        agendamento.setServico(servico);
        agendamento.setDataHora(dataHora);
        Agendamento salvo = agendamentoRepository.saveAndFlush(agendamento);
        if (!mesmoHorario) {
            horarioReservadoRepository.saveAndFlush(new HorarioReservado(salvo));
        }
        return AgendamentoView.from(salvo);
    }

    private Agendamento buscarEntidade(Long id) {
        return agendamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado."));
    }

    private void validarDataHora(LocalDateTime dataHora) {
        if (dataHora == null || !dataHora.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Escolha uma data e horário futuros.");
        }
    }

    private String codigoConsulta() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
