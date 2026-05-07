package com.fluxbarbearia.api.services.validacoes;

import com.fluxbarbearia.api.models.Agendamento;

public interface ValidadorAgendamento {
    void validar(Agendamento agendamento);
}