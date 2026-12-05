package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.example.demo.entity.Agendamento;
import com.example.demo.entity.AgendamentoStatus;
import com.example.demo.entity.Barbeiro;
import com.example.demo.entity.Cliente;
import com.example.demo.entity.Empresa;
import com.example.demo.entity.Servico;
import com.example.demo.entity.Vaga;
import com.example.demo.repository.AgendamentoRepository;
import com.example.demo.repository.BarbeiroRepository;
import com.example.demo.repository.CandidaturaRepository;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.EmpresaRepository;
import com.example.demo.repository.HorarioReservadoRepository;
import com.example.demo.repository.PessoaRepository;
import com.example.demo.repository.ServicoRepository;
import com.example.demo.repository.VagaRepository;
import com.example.demo.service.AgendamentoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FluxosIntegracaoTest {

    private static final String ADMIN_PASSWORD = "admin-integration-password";
    private static final String ADMIN_HASH = new BCryptPasswordEncoder().encode(ADMIN_PASSWORD);
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private BarbeiroRepository barbeiroRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private HorarioReservadoRepository horarioReservadoRepository;

    @Autowired
    private CandidaturaRepository candidaturaRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private VagaRepository vagaRepository;

    @Autowired
    private PessoaRepository pessoaRepository;

    @Autowired
    private AgendamentoService agendamentoService;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    private Long barbeiroId;
    private Long servicoId;
    private Long vagaId;

    @DynamicPropertySource
    static void adminProperties(DynamicPropertyRegistry registry) {
        registry.add("app.admin.username", () -> "admin-integration");
        registry.add("app.admin.password-hash", () -> ADMIN_HASH);
    }

    @BeforeEach
    void prepararDados() {
        horarioReservadoRepository.deleteAll();
        agendamentoRepository.deleteAll();
        candidaturaRepository.deleteAll();
        pessoaRepository.deleteAll();
        vagaRepository.deleteAll();
        clienteRepository.deleteAll();
        servicoRepository.deleteAll();
        barbeiroRepository.deleteAll();

        Barbeiro barbeiro = new Barbeiro("Barbeiro Teste", null);
        barbeiro.setSenhaHash(passwordEncoder.encode("senha-barbeiro"));
        barbeiroId = barbeiroRepository.saveAndFlush(barbeiro).getId();
        servicoId = servicoRepository.saveAndFlush(
                new Servico("Corte de teste", "Serviço de teste")).getId();
        Empresa empresa = empresaRepository.findBySlugIgnoreCase("barbearia").orElseThrow();
        vagaId = vagaRepository.saveAndFlush(new Vaga(
                "Vaga de teste " + System.nanoTime(), "Vaga para testes de integração.",
                "Barbearia", "JUNIOR", "São Paulo", true, empresa, java.util.List.of())).getId();
    }

    @Test
    void cadastroLoginAgendamentoConsultaCancelamentoEConflito() throws Exception {
        registrar("cliente@example.test");
        MockHttpSession sessao = loginCliente("cliente@example.test");
        LocalDateTime dataHora = horarioFuturo();

        MvcResult resultado = criarAgendamento(sessao, dataHora)
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String codigo = extrairCodigo(resultado.getResponse().getRedirectedUrl());
        assertEquals(32, codigo.length());
        assertTrue(codigo.matches("[A-Za-z0-9_-]+"));

        mockMvc.perform(get("/cliente/status").param("codigo", codigo).session(sessao))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().string(org.hamcrest.Matchers.containsString("Barbeiro Teste")));

        MvcResult conflito = criarAgendamento(sessao, dataHora)
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erroAgendamento"))
                .andReturn();
        assertTrue(conflito.getResponse().getRedirectedUrl().contains("/agendamento"));

        Agendamento agendamento = agendamentoRepository.findAll().get(0);
        mockMvc.perform(post("/cliente/cancelar").with(csrf()).session(sessao)
                        .param("agendamentoId", agendamento.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cliente/status?codigo=" + codigo));
        assertEquals(AgendamentoStatus.CANCELADO,
                agendamentoRepository.findById(agendamento.getId()).orElseThrow().getStatus());
        assertFalse(horarioReservadoRepository.existsByBarbeiro_IdAndDataHora(barbeiroId, dataHora));

        criarAgendamento(sessao, dataHora).andExpect(status().is3xxRedirection());
        assertEquals(2, agendamentoRepository.count());
    }

    @Test
    void usuarioNaoConsultaNemCancelaAgendamentoDeOutroCliente() throws Exception {
        registrar("dono@example.test");
        registrar("outro@example.test");
        MockHttpSession sessaoDono = loginCliente("dono@example.test");
        MockHttpSession sessaoOutro = loginCliente("outro@example.test");
        MvcResult resultado = criarAgendamento(sessaoDono, horarioFuturo()).andReturn();
        String codigo = extrairCodigo(resultado.getResponse().getRedirectedUrl());
        Agendamento agendamento = agendamentoRepository.findAll().get(0);

        mockMvc.perform(get("/cliente/status").param("codigo", codigo).session(sessaoOutro))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().string(org.hamcrest.Matchers.containsString("Agendamento não encontrado")));
        mockMvc.perform(post("/cliente/cancelar").with(csrf()).session(sessaoOutro)
                        .param("agendamentoId", agendamento.getId().toString()))
                .andExpect(status().is3xxRedirection());
        assertEquals(AgendamentoStatus.CONFIRMADO,
                agendamentoRepository.findById(agendamento.getId()).orElseThrow().getStatus());
    }

    @Test
    void remarcacaoValidaMantemCodigoERejeitaConflito() throws Exception {
        registrar("primeiro@example.test");
        registrar("segundo@example.test");
        MockHttpSession primeiro = loginCliente("primeiro@example.test");
        MockHttpSession segundo = loginCliente("segundo@example.test");
        LocalDateTime original = horarioFuturo();
        String codigoPrimeiro = extrairCodigo(criarAgendamento(primeiro, original).andReturn()
                .getResponse().getRedirectedUrl());
        LocalDateTime destinoOcupado = original.plusHours(2);
        criarAgendamento(segundo, destinoOcupado).andExpect(status().is3xxRedirection());

        Agendamento primeiroAgendamento = agendamentoRepository.findAll().stream()
                .filter(item -> item.getCodigo().equals(codigoPrimeiro))
                .findFirst().orElseThrow();
        mockMvc.perform(post("/cliente/remarcar").with(csrf()).session(primeiro)
                        .param("agendamentoId", primeiroAgendamento.getId().toString())
                        .param("novaDataHora", DATE_TIME_FORMAT.format(destinoOcupado)))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("mensagem"));
        assertEquals(original, agendamentoRepository.findById(primeiroAgendamento.getId())
                .orElseThrow().getDataHora());

        LocalDateTime novoHorario = original.plusDays(1);
        mockMvc.perform(post("/cliente/remarcar").with(csrf()).session(primeiro)
                        .param("agendamentoId", primeiroAgendamento.getId().toString())
                        .param("novaDataHora", DATE_TIME_FORMAT.format(novoHorario)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cliente/status?codigo=" + codigoPrimeiro));
        assertEquals(novoHorario, agendamentoRepository.findById(primeiroAgendamento.getId())
                .orElseThrow().getDataHora());
        assertFalse(horarioReservadoRepository.existsByBarbeiro_IdAndDataHora(barbeiroId, original));
    }

    @Test
    void administradorFiltraEditaECancelaAgendamento() throws Exception {
        registrar("painel@example.test");
        MockHttpSession clienteSession = loginCliente("painel@example.test");
        LocalDateTime original = horarioFuturo();
        MvcResult resultado = criarAgendamento(clienteSession, original).andReturn();
        String codigo = extrairCodigo(resultado.getResponse().getRedirectedUrl());
        Agendamento agendamento = agendamentoRepository.findAll().get(0);
        MockHttpSession adminSession = loginAdmin();

        mockMvc.perform(get("/admin/painel").session(adminSession)
                        .param("barbeiroId", barbeiroId.toString())
                        .param("data", original.toLocalDate().toString())
                        .param("periodo", "DIA"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().string(org.hamcrest.Matchers.containsString("painel@example.test")));
        mockMvc.perform(get("/admin/editar-agendamento").session(adminSession)
                        .param("agendamentoId", agendamento.getId().toString()))
                .andExpect(status().isOk());

        LocalDateTime novoHorario = original.plusDays(1);
        mockMvc.perform(post("/admin/editar-agendamento").with(csrf()).session(adminSession)
                        .param("agendamentoId", agendamento.getId().toString())
                        .param("barbeiroId", barbeiroId.toString())
                        .param("servicoId", servicoId.toString())
                        .param("dataHorario", DATE_TIME_FORMAT.format(novoHorario)))
                .andExpect(status().is3xxRedirection());
        assertEquals(novoHorario, agendamentoRepository.findById(agendamento.getId())
                .orElseThrow().getDataHora());

        mockMvc.perform(get("/admin/cancelar-agendamento").session(adminSession)
                        .param("agendamentoId", agendamento.getId().toString()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/admin/cancelar-agendamento").with(csrf()).session(adminSession)
                        .param("agendamentoId", agendamento.getId().toString()))
                .andExpect(status().is3xxRedirection());
        assertEquals(AgendamentoStatus.CANCELADO,
                agendamentoRepository.findById(agendamento.getId()).orElseThrow().getStatus());
        assertFalse(horarioReservadoRepository.existsByBarbeiro_IdAndDataHora(barbeiroId, novoHorario));
        assertNotNull(codigo);
    }

    @Test
    void rejeitaAgendamentoPassadoEBarbeiroInexistente() throws Exception {
        registrar("validacao@example.test");
        MockHttpSession session = loginCliente("validacao@example.test");
        LocalDateTime passado = LocalDateTime.now().minusDays(1).withSecond(0).withNano(0);
        mockMvc.perform(post("/agendamento").with(csrf()).session(session)
                        .param("barbeiroId", barbeiroId.toString())
                        .param("servicoId", servicoId.toString())
                        .param("dataHorario", DATE_TIME_FORMAT.format(passado)))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erroAgendamento"));
        mockMvc.perform(post("/agendamento").with(csrf()).session(session)
                        .param("barbeiroId", "999999")
                        .param("servicoId", servicoId.toString())
                        .param("dataHorario", DATE_TIME_FORMAT.format(horarioFuturo())))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erroAgendamento"));
        assertEquals(0, agendamentoRepository.count());
        assertEquals(0, horarioReservadoRepository.count());
    }

    @Test
    void gravacoesConcorrentesNaoReservamMesmoBarbeiroEHorario() throws Exception {
        Cliente primeiro = clienteRepository.saveAndFlush(new Cliente(
                "Cliente Um", "concorrente1@example.test", "11999999991",
                passwordEncoder.encode("senha-concorrente-1")));
        Cliente segundo = clienteRepository.saveAndFlush(new Cliente(
                "Cliente Dois", "concorrente2@example.test", "11999999992",
                passwordEncoder.encode("senha-concorrente-2")));
        LocalDateTime horario = horarioFuturo();
        CountDownLatch inicio = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> reservaUm = executor.submit(() -> tentarReservar(inicio,
                    primeiro.getEmail(), horario));
            Future<Boolean> reservaDois = executor.submit(() -> tentarReservar(inicio,
                    segundo.getEmail(), horario));
            inicio.countDown();
            int reservasCriadas = (reservaUm.get() ? 1 : 0) + (reservaDois.get() ? 1 : 0);
            assertEquals(1, reservasCriadas);
            assertEquals(1, horarioReservadoRepository.count());
            assertEquals(1, agendamentoRepository.count());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void rejeitaCadastroInvalidoERegistraCandidaturaValida() throws Exception {
        mockMvc.perform(post("/cadastro").with(csrf())
                        .param("nome", "Cliente").param("email", "email-invalido")
                        .param("telefone", "123").param("senha", "123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erroCadastro"));
        assertEquals(0, clienteRepository.count());

        mockMvc.perform(post("/candidaturas").with(csrf())
                        .param("nome", "Candidato").param("email", "candidato@example.test")
                        .param("telefone", "11999990000")
                        .param("resumo", "Experiência em atendimento.")
                        .param("vagaId", vagaId.toString())
                        .param("mensagem", "Tenho interesse na vaga."))
                .andExpect(status().is3xxRedirection());
        assertEquals(1, candidaturaRepository.count());

        mockMvc.perform(post("/candidaturas").with(csrf())
                        .param("nome", "").param("email", "inválido").param("mensagem", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erroCandidatura"));
        assertEquals(1, candidaturaRepository.count());
    }

    @Test
    void loteDeCandidaturasInvalidoNaoGravaNenhumaPessoaNemCandidatura() throws Exception {
        long pessoasAntes = pessoaRepository.count();
        String lote = """
                [
                  {
                    "nome": "Candidata válida",
                    "email": "lote-valido@example.test",
                    "telefone": "11999990000",
                    "resumo": "Experiência em atendimento.",
                    "vagaId": %d,
                    "mensagem": "Tenho interesse."
                  },
                  {
                    "nome": "",
                    "email": "lote-invalido@example.test",
                    "telefone": "11888887777",
                    "resumo": "Dados inválidos.",
                    "vagaId": %d,
                    "mensagem": "Tenho interesse."
                  }
                ]
                """.formatted(vagaId, vagaId);

        mockMvc.perform(post("/candidaturas/lote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lote))
                .andExpect(status().isBadRequest());

        assertEquals(pessoasAntes, pessoaRepository.count());
        assertEquals(0, candidaturaRepository.count());
    }

    @Test
    void protegePainelEApiMutavelEPermiteAcoesAdminComCsrf() throws Exception {
        mockMvc.perform(get("/admin/painel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));

        registrar("cliente-api@example.test");
        MockHttpSession clienteSession = loginCliente("cliente-api@example.test");
        mockMvc.perform(post("/api/barbeiros").with(csrf()).session(clienteSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Sem autorização\",\"senha\":\"senha-teste\"}"))
                .andExpect(status().isForbidden());

        MockHttpSession adminSession = loginAdmin();
        mockMvc.perform(get("/admin/painel").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().string(org.hamcrest.Matchers.containsString("Agenda")));

        MvcResult apiResult = mockMvc.perform(get("/api/barbeiros"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().string(org.hamcrest.Matchers.not(
                                org.hamcrest.Matchers.containsString("senhaHash"))))
                .andReturn();
        assertNotNull(apiResult.getResponse().getContentAsString());

        mockMvc.perform(post("/api/barbeiros").with(csrf()).session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Novo Barbeiro\",\"foto\":\"/foto.jpg\",\"senha\":\"senha-inicial\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/admin/servicos").with(csrf()).session(adminSession)
                        .param("nome", "Serviço Admin").param("descricao", "Criado pelo painel"))
                .andExpect(status().is3xxRedirection());
        assertTrue(servicoRepository.existsByNomeIgnoreCase("Serviço Admin"));

        mockMvc.perform(post("/admin/servicos").session(adminSession)
                        .param("nome", "Serviço sem CSRF").param("descricao", "Deve ser rejeitado"))
                .andExpect(status().isForbidden());
    }

    @Test
    void autenticaAdminSomenteComCredencialConfiguradaEHashValido() throws Exception {
        mockMvc.perform(post("/login").with(csrf()).param("tipo", "admin")
                        .param("username", "admin-integration").param("password", "incorreta"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login?erro"));
        MockHttpSession session = loginAdmin();
        assertNotNull(session);
        assertNotEquals(ADMIN_PASSWORD, ADMIN_HASH);
    }

    private void registrar(String email) throws Exception {
        mockMvc.perform(post("/cadastro").with(csrf())
                        .param("nome", "Cliente Teste")
                        .param("email", email)
                        .param("telefone", "11999999999")
                        .param("senha", "senha-cliente-123"))
                .andExpect(status().is3xxRedirection());
    }

    private MockHttpSession loginCliente(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/login").with(csrf())
                        .param("tipo", "cliente")
                        .param("username", email)
                        .param("password", "senha-cliente-123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/agendamento"))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private MockHttpSession loginAdmin() throws Exception {
        MvcResult result = mockMvc.perform(post("/login").with(csrf())
                        .param("tipo", "admin")
                        .param("username", "admin-integration")
                        .param("password", ADMIN_PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/painel"))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private org.springframework.test.web.servlet.ResultActions criarAgendamento(
            MockHttpSession session, LocalDateTime dataHora) throws Exception {
        return mockMvc.perform(post("/agendamento").with(csrf()).session(session)
                .param("barbeiroId", barbeiroId.toString())
                .param("servicoId", servicoId.toString())
                .param("dataHorario", DATE_TIME_FORMAT.format(dataHora)));
    }

    private LocalDateTime horarioFuturo() {
        return LocalDateTime.now().plusDays(2).withSecond(0).withNano(0);
    }

    private boolean tentarReservar(CountDownLatch inicio, String email, LocalDateTime horario) {
        try {
            inicio.await();
            agendamentoService.cadastrar(email, barbeiroId, servicoId, horario);
            return true;
        } catch (RuntimeException ex) {
            return false;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private String extrairCodigo(String url) {
        Matcher matcher = Pattern.compile("[?&]codigo=([A-Za-z0-9_-]+)").matcher(url);
        assertTrue(matcher.find());
        return matcher.group(1);
    }
}
