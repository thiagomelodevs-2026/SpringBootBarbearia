package com.example.demo.controller;

import java.net.URI;
import java.util.List;

import com.example.demo.dto.PessoaRequest;
import com.example.demo.dto.PessoaResponse;
import com.example.demo.service.PessoaService;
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
@RequestMapping("/pessoas")
public class PessoaApiController {

    private final PessoaService service;

    public PessoaApiController(PessoaService service) {
        this.service = service;
    }

    @GetMapping
    public List<PessoaResponse> listar() {
        return service.listar().stream().map(PessoaResponse::from).toList();
    }

    @GetMapping("/{id}")
    public PessoaResponse buscar(@PathVariable Long id) {
        return PessoaResponse.from(service.buscar(id));
    }

    @PostMapping
    public ResponseEntity<PessoaResponse> cadastrar(@RequestBody PessoaRequest dados) {
        PessoaResponse criada = PessoaResponse.from(service.cadastrar(dados));
        return ResponseEntity.created(URI.create("/pessoas/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public PessoaResponse atualizar(@PathVariable Long id, @RequestBody PessoaRequest dados) {
        return PessoaResponse.from(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
