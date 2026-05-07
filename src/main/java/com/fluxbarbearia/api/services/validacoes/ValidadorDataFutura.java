package com.fluxbarbearia.api.services.validacoes;

import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.Agendamento;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Order(1)
public class ValidadorDataFutura implements ValidadorAgendamento {
    @Override
    public void validar(Agendamento agendamento) {
        if (agendamento.getDataHora().isBefore(LocalDateTime.now())) {
            throw new RegraNegocioException("Não é possível realizar um agendamento para uma data ou hora que já passou.");
        }
    }
}
