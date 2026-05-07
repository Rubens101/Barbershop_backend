package com.fluxbarbearia.api.exceptions;

import java.time.Instant;
import java.util.List;

/**
 * Envelope para erros de Bean Validation (HTTP 400): lista explícita de campos inválidos.
 */
public record ErroValidacaoCamposResponse(
        Instant ocorridoEm,
        List<CampoInvalido> camposInvalidos
) {
    public record CampoInvalido(String campo, String mensagem) {}
}
