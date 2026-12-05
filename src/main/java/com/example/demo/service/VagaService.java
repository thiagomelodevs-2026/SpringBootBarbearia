package com.example.demo.service;

import java.util.List;
import java.util.Locale;

import com.example.demo.dto.VagaRequest;
import com.example.demo.dto.VagasEstatisticas;
import com.example.demo.entity.Empresa;
import com.example.demo.entity.Vaga;
import com.example.demo.repository.EmpresaRepository;
import com.example.demo.repository.VagaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VagaService {

    private static final List<String> CAMPOS_ORDENACAO =
            List.of("id", "titulo", "area", "senioridade", "local");

    private final VagaRepository vagaRepository;
    private final EmpresaRepository empresaRepository;

    public VagaService(VagaRepository vagaRepository, EmpresaRepository empresaRepository) {
        this.vagaRepository = vagaRepository;
        this.empresaRepository = empresaRepository;
    }

    @Transactional(readOnly = true)
    public Page<Vaga> listar(int pagina, int tamanho, String ordenacao, String termo) {
        if (pagina < 1 || tamanho < 1 || tamanho > 50) {
            throw new IllegalArgumentException("A página deve ser positiva e o tamanho deve estar entre 1 e 50.");
        }
        String[] partes = (ordenacao == null || ordenacao.isBlank() ? "id,asc" : ordenacao.trim()).split(",");
        String campo = partes[0].trim();
        if (!CAMPOS_ORDENACAO.contains(campo) || partes.length > 2) {
            throw new IllegalArgumentException("Campo de ordenação inválido.");
        }
        Sort.Direction direcao;
        try {
            direcao = partes.length == 1 ? Sort.Direction.ASC
                    : Sort.Direction.fromString(partes[1].trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Direção de ordenação deve ser asc ou desc.");
        }
        PageRequest request = PageRequest.of(pagina - 1, tamanho, Sort.by(direcao, campo));
        String busca = termo == null ? "" : termo.trim();
        if (busca.isBlank()) {
            return vagaRepository.findAll(request);
        }
        return vagaRepository
                .findByTituloContainingIgnoreCaseOrDescricaoContainingIgnoreCaseOrAreaContainingIgnoreCase(
                        busca, busca, busca, request);
    }

    @Transactional(readOnly = true)
    public Vaga buscar(Long id) {
        return vagaRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Vaga não encontrada."));
    }

    @Transactional
    public Vaga cadastrar(VagaRequest dados) {
        validar(dados);
        Empresa empresa = empresaRepository.findById(dados.empresaId())
                .orElseThrow(() -> new EntityNotFoundException("Empresa não encontrada."));
        return vagaRepository.save(criar(dados, empresa));
    }

    @Transactional
    public Vaga atualizar(Long id, VagaRequest dados) {
        validar(dados);
        Vaga vaga = buscar(id);
        Empresa empresa = empresaRepository.findById(dados.empresaId())
                .orElseThrow(() -> new EntityNotFoundException("Empresa não encontrada."));
        Vaga atualizada = criar(dados, empresa);
        vaga.setTitulo(atualizada.getTitulo());
        vaga.setDescricao(atualizada.getDescricao());
        vaga.setArea(atualizada.getArea());
        vaga.setSenioridade(atualizada.getSenioridade());
        vaga.setLocal(atualizada.getLocal());
        vaga.setAceitaIniciante(atualizada.isAceitaIniciante());
        vaga.setEmpresa(empresa);
        vaga.getTecnologias().clear();
        vaga.getTecnologias().addAll(atualizada.getTecnologias());
        return vagaRepository.save(vaga);
    }

    @Transactional
    public void excluir(Long id) {
        vagaRepository.delete(buscar(id));
    }

    @Transactional(readOnly = true)
    public VagasEstatisticas estatisticas() {
        List<VagasEstatisticas.EmpresaContagem> porEmpresa = vagaRepository.contarPorEmpresa().stream()
                .map(item -> new VagasEstatisticas.EmpresaContagem(item.getNome(), item.getTotal()))
                .toList();
        return new VagasEstatisticas(vagaRepository.count(), vagaRepository.countByAceitaInicianteTrue(),
                porEmpresa);
    }

    private Vaga criar(VagaRequest dados, Empresa empresa) {
        List<String> tecnologias = dados.tecnologias() == null ? List.of()
                : dados.tecnologias().stream().map(String::trim).filter(valor -> !valor.isBlank())
                        .distinct().toList();
        return new Vaga(dados.titulo().trim(), dados.descricao().trim(), dados.area().trim(),
                dados.senioridade().trim(), dados.local().trim(), dados.aceitaIniciante(),
                empresa, tecnologias);
    }

    private void validar(VagaRequest dados) {
        if (dados == null || vazio(dados.titulo()) || dados.titulo().trim().length() > 120
                || vazio(dados.descricao()) || dados.descricao().trim().length() > 3000
                || vazio(dados.area()) || dados.area().trim().length() > 80
                || vazio(dados.senioridade()) || dados.senioridade().trim().length() > 40
                || vazio(dados.local()) || dados.local().trim().length() > 120
                || dados.empresaId() == null) {
            throw new IllegalArgumentException("Preencha todos os dados obrigatórios da vaga.");
        }
        if (dados.tecnologias() != null && dados.tecnologias().stream()
                .anyMatch(tecnologia -> tecnologia == null || tecnologia.trim().length() > 80)) {
            throw new IllegalArgumentException("Cada tecnologia pode ter no máximo 80 caracteres.");
        }
    }

    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
