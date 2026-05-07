package com.fluxbarbearia.api.dtos;

import jakarta.validation.constraints.NotBlank;

public record CancelamentoAgendamentoDTO(
        @NotBlank(message = "O motivo do cancelamento é obrigatório")
        String motivoCancelamento
) {}
