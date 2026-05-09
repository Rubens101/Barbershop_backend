package com.fluxbarbearia.api.dtos;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Projeção leve para listagens paginadas (sem carregar a entidade completa na memória).
 */
public record AgendamentoResumoDTO(
        Long id,
        @Schema(type = "string", pattern = "dd/MM/yyyy HH:mm", example = "15/05/2026 14:30") // ADICIONE AQUI
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm")
        LocalDateTime dataHora,
        String status,
        String nomeCliente,
        String nomeProfissional,
        String nomeServico,
        Double precoServico
) {}
