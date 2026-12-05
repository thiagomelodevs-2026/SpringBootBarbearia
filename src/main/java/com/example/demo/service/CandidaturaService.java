package com.example.demo.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.example.demo.dto.CandidaturaLoteItem;
import com.example.demo.dto.CandidaturaRequest;
import com.example.demo.dto.CandidaturaResponse;
import com.example.demo.entity.Candidatura;
import com.example.demo.entity.CandidaturaStatus;
import com.example.demo.entity.Pessoa;
import com.example.demo.entity.Vaga;
import com.example.demo.repository.CandidaturaRepository;
import com.example.demo.repository.PessoaRepository;
import com.example.demo.repository.VagaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidaturaService {

    private static final int LIMITE_LOTE = 100;

    private final CandidaturaRepository candidaturaRepository;
    private final PessoaRepository pessoaRepository;
    private final VagaRepository vagaRepository;

    public CandidaturaService(CandidaturaRepository candidaturaRepository,
                              PessoaRepository pessoaRepository,
                              VagaRepository vagaRepository) {
        this.candidaturaRepository = candidaturaRepository;
        this.pessoaRepository = pessoaRepository;
        this.vagaRepository = vagaRepository;
    }

    @Transactional(readOnly = true)
    public List<CandidaturaResponse> listar() {
        return candidaturaRepository.findAll().stream().map(CandidaturaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidaturaResponse buscar(Long id) {
        return CandidaturaResponse.from(buscarEntidade(id));
    }

    @Transactional
    public CandidaturaResponse cadastrar(CandidaturaRequest dados) {
        validar(dados);
        Pessoa pessoa = pessoaRepository.findById(dados.pessoaId())
                .orElseThrow(() -> new EntityNotFoundException("Pessoa não encontrada."));
        Vaga vaga = buscarVaga(dados.vagaId());
        verificarDuplicidade(pessoa.getId(), vaga.getId(), null);
        CandidaturaStatus status = dados.status() == null ? CandidaturaStatus.RECEBIDA : dados.status();
        return CandidaturaResponse.from(candidaturaRepository.save(
                new Candidatura(pessoa, vaga, dados.mensagem().trim(), status)));
    }

    @Transactional
    public CandidaturaResponse atualizar(Long id, CandidaturaRequest dados) {
        validar(dados);
        Candidatura candidatura = buscarEntidade(id);
        Pessoa pessoa = pessoaRepository.findById(dados.pessoaId())
                .orElseThrow(() -> new EntityNotFoundException("Pessoa não encontrada."));
        Vaga vaga = buscarVaga(dados.vagaId());
        verificarDuplicidade(pessoa.getId(), vaga.getId(), id);
        candidatura.setPessoa(pessoa);
        candidatura.setVaga(vaga);
        candidatura.setNome(pessoa.getNome());
        candidatura.setEmail(pessoa.getEmail());
        candidatura.setMensagem(dados.mensagem().trim());
        if (dados.status() != null) {
            candidatura.setStatus(dados.status());
        }
        return CandidaturaResponse.from(candidaturaRepository.save(candidatura));
    }

    @Transactional
    public void excluir(Long id) {
        candidaturaRepository.delete(buscarEntidade(id));
    }

    @Transactional
    public List<CandidaturaResponse> cadastrarLote(List<CandidaturaLoteItem> itens) {
        if (itens == null || itens.isEmpty() || itens.size() > LIMITE_LOTE) {
            throw new IllegalArgumentException("Envie entre 1 e 100 candidaturas por lote.");
        }

        List<ItemNormalizado> normalizados = itens.stream().map(this::normalizar).toList();
        Set<String> combinacoes = new HashSet<>();
        for (ItemNormalizado item : normalizados) {
            if (!combinacoes.add(item.email() + ":" + item.vagaId())) {
                throw new IllegalArgumentException("O lote contém candidaturas repetidas para a mesma vaga.");
            }
            Pessoa existente = pessoaRepository.findByEmailIgnoreCase(item.email()).orElse(null);
            if (existente != null) {
                verificarDuplicidade(existente.getId(), item.vagaId(), null);
            }
            buscarVaga(item.vagaId());
        }

        List<CandidaturaResponse> respostas = new ArrayList<>();
        for (ItemNormalizado item : normalizados) {
            Pessoa pessoa = pessoaRepository.findByEmailIgnoreCase(item.email())
                    .orElseGet(() -> pessoaRepository.save(new Pessoa(
                            item.nome(), item.email(), item.telefone(), item.resumo())));
            Vaga vaga = buscarVaga(item.vagaId());
            Candidatura candidatura = candidaturaRepository.save(
                    new Candidatura(pessoa, vaga, item.mensagem(), CandidaturaStatus.RECEBIDA));
            respostas.add(CandidaturaResponse.from(candidatura));
        }
        return List.copyOf(respostas);
    }

    @Transactional
    public CandidaturaResponse candidatarPelaPagina(String nome, String email, String telefone,
                                                     String resumo, Long vagaId, String mensagem) {
        if (telefone == null || telefone.isBlank()) {
            telefone = "Não informado";
        }
        if (resumo == null || resumo.isBlank()) {
            resumo = "Candidato interessado em uma oportunidade na barbearia.";
        }
        if (vagaId == null) {
            vagaId = vagaRepository.findAll(org.springframework.data.domain.Sort.by("id")).stream()
                    .map(Vaga::getId).findFirst()
                    .orElseThrow(() -> new EntityNotFoundException("Não há vagas disponíveis."));
        }
        ItemNormalizado item = normalizar(new CandidaturaLoteItem(
                nome, email, telefone, resumo, vagaId, mensagem));
        Vaga vaga = buscarVaga(item.vagaId());
        Pessoa pessoa = pessoaRepository.findByEmailIgnoreCase(item.email())
                .orElseGet(() -> pessoaRepository.save(new Pessoa(
                        item.nome(), item.email(), item.telefone(), item.resumo())));
        verificarDuplicidade(pessoa.getId(), vaga.getId(), null);
        return CandidaturaResponse.from(candidaturaRepository.save(
                new Candidatura(pessoa, vaga, item.mensagem(), CandidaturaStatus.RECEBIDA)));
    }

    private Candidatura buscarEntidade(Long id) {
        return candidaturaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Candidatura não encontrada."));
    }

    private Vaga buscarVaga(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Informe uma vaga.");
        }
        return vagaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vaga não encontrada."));
    }

    private void verificarDuplicidade(Long pessoaId, Long vagaId, Long candidaturaAtual) {
        candidaturaRepository.findByPessoa_IdAndVaga_Id(pessoaId, vagaId)
                .filter(candidatura -> !candidatura.getId().equals(candidaturaAtual))
                .ifPresent(candidatura -> {
            throw new IllegalArgumentException("Essa pessoa já se candidatou a essa vaga.");
        });
    }

    private void validar(CandidaturaRequest dados) {
        if (dados == null || dados.pessoaId() == null || dados.vagaId() == null
                || vazio(dados.mensagem()) || dados.mensagem().trim().length() > 3000) {
            throw new IllegalArgumentException("Informe pessoa, vaga e uma mensagem válida.");
        }
    }

    private ItemNormalizado normalizar(CandidaturaLoteItem item) {
        if (item == null || vazio(item.nome()) || item.nome().trim().length() > 120
                || vazio(item.email()) || item.email().trim().length() > 320
                || !item.email().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || vazio(item.telefone()) || item.telefone().trim().length() > 40
                || vazio(item.resumo()) || item.resumo().trim().length() > 1000
                || item.vagaId() == null || vazio(item.mensagem()) || item.mensagem().trim().length() > 3000) {
            throw new IllegalArgumentException("Cada item deve ter dados válidos de pessoa, vaga e mensagem.");
        }
        return new ItemNormalizado(item.nome().trim(), item.email().trim().toLowerCase(Locale.ROOT),
                item.telefone().trim(), item.resumo().trim(), item.vagaId(), item.mensagem().trim());
    }

    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }

    private record ItemNormalizado(String nome, String email, String telefone, String resumo,
                                   Long vagaId, String mensagem) {
    }
}
