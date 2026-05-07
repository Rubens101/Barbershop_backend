package com.fluxbarbearia.api.dtos;

import java.time.LocalDateTime;

/**
 * Projeção leve para listagens paginadas (sem carregar a entidade completa na memória).
 */
public record AgendamentoResumoDTO(
        Long id,
        LocalDateTime dataHora,
        String status,
        String nomeCliente,
        String nomeProfissional,
        String nomeServico,
        Double precoServico
) {}
