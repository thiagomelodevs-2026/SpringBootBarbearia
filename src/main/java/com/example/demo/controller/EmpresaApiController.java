package com.example.demo.controller;

import java.net.URI;
import java.util.List;

import com.example.demo.dto.EmpresaRequest;
import com.example.demo.dto.EmpresaResponse;
import com.example.demo.service.EmpresaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/empresas")
public class EmpresaApiController {

    private final EmpresaService service;

    public EmpresaApiController(EmpresaService service) {
        this.service = service;
    }

    @GetMapping
    public List<EmpresaResponse> listar() {
        return service.listar().stream().map(EmpresaResponse::from).toList();
    }

    @GetMapping("/{id}")
    public EmpresaResponse buscar(@PathVariable Long id) {
        return EmpresaResponse.from(service.buscar(id));
    }

    @GetMapping("/slug/{slug}")
    public EmpresaResponse buscarPorSlug(@PathVariable String slug) {
        return EmpresaResponse.from(service.buscarPorSlug(slug));
    }

    @PostMapping
    public ResponseEntity<EmpresaResponse> cadastrar(@RequestBody EmpresaRequest dados) {
        EmpresaResponse criada = EmpresaResponse.from(service.cadastrar(dados));
        return ResponseEntity.created(URI.create("/empresas/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public EmpresaResponse atualizar(@PathVariable Long id, @RequestBody EmpresaRequest dados) {
        return EmpresaResponse.from(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
