package com.example.demo.controller;

import com.example.demo.service.CandidaturaService;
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
                            @RequestParam String mensagem, RedirectAttributes redirectAttributes) {
        try {
            candidaturaService.cadastrar(nome, email, mensagem);
            redirectAttributes.addFlashAttribute("mensagem", "Candidatura enviada com sucesso.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erroCandidatura", ex.getMessage());
        }
        return "redirect:/trabalhe-conosco";
    }
}
