package com.fluxbarbearia.api.infra;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<MensagemErro> handleRuntime(RuntimeException ex) {
        // Transforma o erro 500 em um 400 amigável para o frontend
        var erro = new MensagemErro(ex.getMessage());
        return ResponseEntity.badRequest().body(erro);
    }

    // Record auxiliar para formatar o JSON de erro
    public record MensagemErro(String mensagem) {}
}