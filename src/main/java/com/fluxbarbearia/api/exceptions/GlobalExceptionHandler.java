package com.fluxbarbearia.api.exceptions;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroValidacaoCamposResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Instant agora = Instant.now();
        List<ErroValidacaoCamposResponse.CampoInvalido> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ErroValidacaoCamposResponse.CampoInvalido(fe.getField(), fe.getDefaultMessage()))
                .toList();
        ErroValidacaoCamposResponse body = new ErroValidacaoCamposResponse(agora, campos);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroPadraoResponse> handleRegraNegocio(RegraNegocioException ex) {
        ErroPadraoResponse body = new ErroPadraoResponse(ex.getMessage(), Instant.now());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
    }

    @ExceptionHandler(EntidadeNaoEncontradaException.class)
    public ResponseEntity<ErroPadraoResponse> handleEntidadeNaoEncontrada(EntidadeNaoEncontradaException ex) {
        ErroPadraoResponse body = new ErroPadraoResponse(ex.getMessage(), Instant.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErroPadraoResponse> handleEntityNotFound(EntityNotFoundException ex) {
        ErroPadraoResponse body = new ErroPadraoResponse(ex.getMessage(), Instant.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroPadraoResponse> handleAccessDenied(AccessDeniedException ex) {
        String mensagem = ex.getMessage() != null && !ex.getMessage().isBlank()
                ? ex.getMessage()
                : "Acesso negado. Verifique se seu usuário possui permissão para esta operação.";
        ErroPadraoResponse body = new ErroPadraoResponse(mensagem, Instant.now());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

}
