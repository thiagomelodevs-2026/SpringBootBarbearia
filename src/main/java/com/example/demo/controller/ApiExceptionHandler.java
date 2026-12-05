package com.example.demo.controller;

import java.util.Map;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> naoEncontrado(EntityNotFoundException erro) {
        return resposta(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> argumentoInvalido(IllegalArgumentException erro) {
        return resposta(HttpStatus.BAD_REQUEST, erro.getMessage());
    }

    @ExceptionHandler({
            DataIntegrityViolationException.class,
            org.springframework.dao.DuplicateKeyException.class
    })
    public ResponseEntity<Map<String, String>> conflito(Exception erro) {
        return resposta(HttpStatus.CONFLICT, "A operação conflita com dados existentes ou relacionados.");
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<Map<String, String>> requisicaoInvalida(Exception erro) {
        return resposta(HttpStatus.BAD_REQUEST, "Confira os parâmetros e o formato do corpo enviado.");
    }

    private ResponseEntity<Map<String, String>> resposta(HttpStatus status, String mensagem) {
        String erro = mensagem == null || mensagem.isBlank() ? status.getReasonPhrase() : mensagem;
        return ResponseEntity.status(status).body(Map.of("erro", erro));
    }
}
