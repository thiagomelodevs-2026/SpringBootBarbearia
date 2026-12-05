package com.example.demo.controller;

import java.net.URI;

import com.example.demo.dto.VagaRequest;
import com.example.demo.dto.VagaResponse;
import com.example.demo.dto.VagasEstatisticas;
import com.example.demo.service.VagaService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vagas")
public class VagaApiController {

    private final VagaService service;

    public VagaApiController(VagaService service) {
        this.service = service;
    }

    @GetMapping
    public Page<VagaResponse> listar(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id,asc") String sort,
            @RequestParam(required = false) String q) {
        return service.listar(page, size, sort, q).map(VagaResponse::from);
    }

    @GetMapping("/busca")
    public Page<VagaResponse> buscar(
            @RequestParam String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id,asc") String sort) {
        return service.listar(page, size, sort, q).map(VagaResponse::from);
    }

    @GetMapping("/estatisticas")
    public VagasEstatisticas estatisticas() {
        return service.estatisticas();
    }

    @GetMapping("/{id}")
    public VagaResponse buscarPorId(@PathVariable Long id) {
        return VagaResponse.from(service.buscar(id));
    }

    @PostMapping
    public ResponseEntity<VagaResponse> cadastrar(@RequestBody VagaRequest dados) {
        VagaResponse criada = VagaResponse.from(service.cadastrar(dados));
        return ResponseEntity.created(URI.create("/vagas/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public VagaResponse atualizar(@PathVariable Long id, @RequestBody VagaRequest dados) {
        return VagaResponse.from(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

}
