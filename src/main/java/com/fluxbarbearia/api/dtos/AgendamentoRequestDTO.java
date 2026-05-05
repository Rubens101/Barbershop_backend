package com.fluxbarbearia.api.dtos;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Corpo da requisição para criar agendamento. O usuário é sempre o autenticado;
 * o cliente não envia (nem altera) {@code usuarioId} pelo JSON.
 */
public record AgendamentoRequestDTO(
        @NotNull(message = "O profissional é obrigatório") Long profissionalId,
        @NotNull(message = "O serviço é obrigatório") Long servicoId,
        @NotNull(message = "A unidade é obrigatória") Long unidadeId,
        @NotNull(message = "A data e hora são obrigatórias")
        @Future(message = "Você não pode agendar um horário que já passou")
        LocalDateTime dataHora
) {}
