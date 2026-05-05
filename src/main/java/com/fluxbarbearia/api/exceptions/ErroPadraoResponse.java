package com.fluxbarbearia.api.exceptions;

import java.time.Instant;

public record ErroPadraoResponse(String mensagem, Instant ocorridoEm) {}
