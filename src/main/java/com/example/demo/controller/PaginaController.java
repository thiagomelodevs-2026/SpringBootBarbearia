package com.example.demo.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.entity.Barbeiro;
import com.example.demo.entity.Servico;
import com.example.demo.service.AgendamentoService;
import com.example.demo.service.BarbeiroService;
import com.example.demo.service.ClienteService;
import com.example.demo.service.ServicoService;
import com.example.demo.service.VagaService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PaginaController {

    private final BarbeiroService barbeiroService;
    private final ServicoService servicoService;
    private final AgendamentoService agendamentoService;
    private final ClienteService clienteService;
    private final VagaService vagaService;

    public PaginaController(BarbeiroService barbeiroService, ServicoService servicoService,
                            AgendamentoService agendamentoService, ClienteService clienteService,
                            VagaService vagaService) {
        this.barbeiroService = barbeiroService;
        this.servicoService = servicoService;
        this.agendamentoService = agendamentoService;
        this.clienteService = clienteService;
        this.vagaService = vagaService;
    }

    @GetMapping({"/", "/agendar"})
    public String paginaInicial() {
        return "agendar/index";
    }

    @GetMapping("/cadastro")
    public String cadastro() {
        return "cliente/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrarCliente(@RequestParam String nome, @RequestParam String email,
                                   @RequestParam String telefone, @RequestParam String senha,
                                   RedirectAttributes redirectAttributes) {
        try {
            clienteService.cadastrar(nome, email, telefone, senha);
            redirectAttributes.addFlashAttribute("mensagem", "Cadastro realizado. Entre para continuar.");
            return "redirect:/cliente/login";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erroCadastro", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("erroCadastro",
                    "Não foi possível cadastrar esse e-mail. Confira se ele já possui uma conta.");
        }
        return "redirect:/cadastro";
    }

    @GetMapping("/cliente/login")
    public String loginCliente() {
        return "cliente/login";
    }

    @GetMapping("/agendamento")
    public String agendamento(Model model) {
        model.addAttribute("barbeiros", barbeiroService.listar());
        model.addAttribute("servicos", servicoService.listarAtivos());
        return "cliente/agendamento";
    }

    @PostMapping("/agendamento")
    public String cadastrarAgendamento(@RequestParam Long barbeiroId, @RequestParam Long servicoId,
                                       @RequestParam LocalDateTime dataHorario,
                                       Authentication authentication,
                                       RedirectAttributes redirectAttributes) {
        try {
            AgendamentoView agendamento = agendamentoService.cadastrar(
                    authentication.getName(), barbeiroId, servicoId, dataHorario);
            redirectAttributes.addFlashAttribute("mensagem", "Agendamento realizado com sucesso.");
            return "redirect:/cliente/status?codigo=" + agendamento.codigo();
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erroAgendamento", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("erroAgendamento",
                    "Esse horário acabou de ser reservado. Escolha outro.");
        }
        return "redirect:/agendamento";
    }

    @GetMapping("/servicos")
    public String servicos(Model model) {
        model.addAttribute("servicos", servicoService.listarAtivos());
        return "servicos/index";
    }

    @GetMapping("/equipe")
    public String equipe(Model model) {
        model.addAttribute("barbeiros", barbeiroService.listar());
        return "equipe/index";
    }

    @GetMapping("/trabalhe-conosco")
    public String trabalheConosco(Model model) {
        model.addAttribute("vagas", vagaService.listar(1, 50, "titulo,asc", null).getContent());
        return "vagas/index";
    }

    @GetMapping("/admin/login")
    public String loginAdmin() {
        return "admin/login";
    }

    @GetMapping({"/admin/painel", "/admin/painel-agenda"})
    public String painelAdmin(@RequestParam(required = false) Long barbeiroId,
                              @RequestParam(required = false) LocalDate data,
                              @RequestParam(required = false) String periodo,
                              Model model) {
        List<Barbeiro> barbeiros = barbeiroService.listar();
        List<Servico> servicos = servicoService.listarAtivos();
        model.addAttribute("barbeiros", barbeiros);
        model.addAttribute("servicos", servicos);
        model.addAttribute("agendamentos", agendamentoService.listarAdmin(barbeiroId, data, periodo));
        model.addAttribute("barbeiroIdSelecionado", barbeiroId);
        model.addAttribute("dataSelecionada", data);
        model.addAttribute("periodoSelecionado", periodo);
        return "admin/painel-agenda";
    }

    @PostMapping("/admin/servicos")
    public String cadastrarServico(@RequestParam String nome, @RequestParam String descricao,
                                   RedirectAttributes redirectAttributes) {
        try {
            servicoService.cadastrar(nome, descricao);
            redirectAttributes.addFlashAttribute("mensagemAdmin", "Serviço cadastrado.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erroAdmin", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("erroAdmin", "Já existe um serviço com esse nome.");
        }
        return "redirect:/admin/painel";
    }

    @GetMapping("/admin/editar-agendamento")
    public String editarAgendamento(@RequestParam Long agendamentoId, Model model) {
        model.addAttribute("agendamento", agendamentoService.buscarAdmin(agendamentoId));
        model.addAttribute("barbeiros", barbeiroService.listar());
        model.addAttribute("servicos", servicoService.listarAtivos());
        return "admin/editar-agendamento";
    }

    @PostMapping("/admin/editar-agendamento")
    public String salvarEdicaoAgendamento(@RequestParam Long agendamentoId,
                                          @RequestParam Long barbeiroId,
                                          @RequestParam Long servicoId,
                                          @RequestParam LocalDateTime dataHorario,
                                          RedirectAttributes redirectAttributes) {
        try {
            agendamentoService.atualizarAdmin(agendamentoId, barbeiroId, servicoId, dataHorario);
            redirectAttributes.addFlashAttribute("mensagemAdmin", "Agendamento atualizado.");
            return "redirect:/admin/painel";
        } catch (IllegalArgumentException | EntityNotFoundException ex) {
            redirectAttributes.addFlashAttribute("erroAdmin", ex.getMessage());
            return "redirect:/admin/editar-agendamento?agendamentoId=" + agendamentoId;
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("erroAdmin",
                    "Esse horário acabou de ser reservado. Escolha outro.");
            return "redirect:/admin/editar-agendamento?agendamentoId=" + agendamentoId;
        }
    }

    @GetMapping("/admin/cancelar-agendamento")
    public String confirmarCancelamentoAdmin(@RequestParam Long agendamentoId, Model model) {
        model.addAttribute("agendamento", agendamentoService.buscarAdmin(agendamentoId));
        return "admin/cancelar-agendamento";
    }

    @PostMapping("/admin/cancelar-agendamento")
    public String cancelarAgendamentoAdmin(@RequestParam Long agendamentoId,
                                           RedirectAttributes redirectAttributes) {
        agendamentoService.cancelarAdmin(agendamentoId);
        redirectAttributes.addFlashAttribute("mensagemAdmin", "Agendamento cancelado.");
        return "redirect:/admin/painel";
    }

    @GetMapping("/cliente/status")
    public String statusCliente(@RequestParam(required = false) String codigo,
                                Authentication authentication, Model model) {
        model.addAttribute("codigo", codigo);
        if (codigo != null && !codigo.isBlank()) {
            try {
                model.addAttribute("agendamento",
                        agendamentoService.consultar(codigo, authentication.getName()));
            } catch (EntityNotFoundException ex) {
                model.addAttribute("agendamento", null);
            }
        }
        return "cliente/status";
    }

    @GetMapping("/cliente/cancelar")
    public String cancelarCliente(@RequestParam Long agendamentoId,
                                  Authentication authentication, Model model) {
        model.addAttribute("agendamento",
                agendamentoService.buscarCliente(agendamentoId, authentication.getName()));
        return "cliente/cancelar";
    }

    @PostMapping("/cliente/cancelar")
    public String confirmarCancelamento(@RequestParam Long agendamentoId,
                                        Authentication authentication,
                                        RedirectAttributes redirectAttributes) {
        try {
            AgendamentoView agendamento = agendamentoService.cancelarCliente(
                    agendamentoId, authentication.getName());
            redirectAttributes.addFlashAttribute("mensagem", "Agendamento cancelado.");
            return "redirect:/cliente/status?codigo=" + agendamento.codigo();
        } catch (EntityNotFoundException ex) {
            redirectAttributes.addFlashAttribute("mensagem", "Agendamento não encontrado.");
            return "redirect:/cliente/status";
        }
    }

    @GetMapping("/cliente/remarcar")
    public String remarcarCliente(@RequestParam Long agendamentoId,
                                  Authentication authentication, Model model) {
        model.addAttribute("agendamento",
                agendamentoService.buscarCliente(agendamentoId, authentication.getName()));
        return "cliente/remarcar";
    }

    @PostMapping("/cliente/remarcar")
    public String confirmarRemarcacao(@RequestParam Long agendamentoId,
                                      @RequestParam LocalDateTime novaDataHora,
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {
        try {
            AgendamentoView agendamento = agendamentoService.remarcarCliente(
                    agendamentoId, authentication.getName(), novaDataHora);
            redirectAttributes.addFlashAttribute("mensagem", "Agendamento remarcado.");
            return "redirect:/cliente/status?codigo=" + agendamento.codigo();
        } catch (IllegalArgumentException | EntityNotFoundException ex) {
            redirectAttributes.addFlashAttribute("mensagem", ex.getMessage());
            return "redirect:/cliente/status";
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("mensagem",
                    "Esse horário acabou de ser reservado. Escolha outro.");
            return "redirect:/cliente/status";
        }
    }
}
