package com.fluxbarbearia.api.dtos;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Corpo da requisição para criar agendamento. O usuário é sempre o autenticado;
 * o cliente não envia {@code usuarioId}. {@code profissionalId} pode ser omitido ou nulo para
 * atribuir automaticamente o primeiro barbeiro livre naquele horário.
 */
public record AgendamentoRequestDTO(
        Long profissionalId,
        @NotNull(message = "O serviço é obrigatório") Long servicoId,
        @NotNull(message = "A unidade é obrigatória") Long unidadeId,
        @NotNull(message = "A data e hora são obrigatórias")
        @Future(message = "Você não pode agendar um horário que já passou")

        @Schema(type = "string", pattern = "dd/MM/yyyy HH:mm", example = "15/05/2026 14:30") // ADICIONE ESTA LINHA
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm")         // ADICIONE ESTA LINHA
        @NotNull(message = "A data e hora são obrigatórias")
        @Future(message = "Você não pode agendar um horário que já passou")
        LocalDateTime dataHora
) {}
