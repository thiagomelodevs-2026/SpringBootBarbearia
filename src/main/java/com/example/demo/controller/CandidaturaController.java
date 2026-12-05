package com.example.demo.controller;

import com.example.demo.service.CandidaturaService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CandidaturaController {

    private final CandidaturaService candidaturaService;

    public CandidaturaController(CandidaturaService candidaturaService) {
        this.candidaturaService = candidaturaService;
    }

    @PostMapping("/candidaturas")
    public String cadastrar(@RequestParam String nome, @RequestParam String email,
                            @RequestParam(required = false) String telefone,
                            @RequestParam(required = false) String resumo,
                            @RequestParam(required = false) Long vagaId,
                            @RequestParam String mensagem,
                            RedirectAttributes redirectAttributes) {
        try {
            candidaturaService.candidatarPelaPagina(nome, email, telefone, resumo, vagaId, mensagem);
            redirectAttributes.addFlashAttribute("mensagem", "Candidatura enviada com sucesso.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erroCandidatura", ex.getMessage());
        } catch (EntityNotFoundException ex) {
            redirectAttributes.addFlashAttribute("erroCandidatura", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("erroCandidatura",
                    "Já existe uma candidatura dessa pessoa para essa vaga.");
        }
        return "redirect:/trabalhe-conosco";
    }
}
