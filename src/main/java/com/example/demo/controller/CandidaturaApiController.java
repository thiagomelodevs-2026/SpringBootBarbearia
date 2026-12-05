package com.example.demo.controller;

import java.net.URI;
import java.util.List;

import com.example.demo.dto.CandidaturaLoteItem;
import com.example.demo.dto.CandidaturaRequest;
import com.example.demo.dto.CandidaturaResponse;
import com.example.demo.service.CandidaturaService;
import org.springframework.http.MediaType;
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
@RequestMapping("/candidaturas")
public class CandidaturaApiController {

    private final CandidaturaService service;

    public CandidaturaApiController(CandidaturaService service) {
        this.service = service;
    }

    @GetMapping
    public List<CandidaturaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public CandidaturaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CandidaturaResponse> cadastrar(@RequestBody CandidaturaRequest dados) {
        CandidaturaResponse criada = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/candidaturas/" + criada.id())).body(criada);
    }

    @PostMapping("/lote")
    public ResponseEntity<List<CandidaturaResponse>> cadastrarLote(
            @RequestBody List<CandidaturaLoteItem> itens) {
        return ResponseEntity.status(201).body(service.cadastrarLote(itens));
    }

    @PutMapping("/{id}")
    public CandidaturaResponse atualizar(@PathVariable Long id, @RequestBody CandidaturaRequest dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
