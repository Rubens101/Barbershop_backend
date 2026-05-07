package com.fluxbarbearia.api.services.validacoes;

import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.Agendamento;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class ValidadorSlot30Minutos implements ValidadorAgendamento {

    @Override
    public void validar(Agendamento agendamento) {
        var dt = agendamento.getDataHora();
        int m = dt.getMinute();
        if (dt.getSecond() != 0 || dt.getNano() != 0 || m % 30 != 0) {
            throw new RegraNegocioException(
                    "Os agendamentos devem ser feitos em intervalos de 30 em 30 minutos (ex.: 08:00, 08:30).");
        }
    }
}
