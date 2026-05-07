package com.fluxbarbearia.api.services.validacoes;

import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.Agendamento;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorDataFuturaTest {

    private final ValidadorDataFutura validador = new ValidadorDataFutura();

    @Test
    void deveLancarRegraNegocio_quandoDataEstiverNoPassado() {
        Agendamento agendamento = new Agendamento();
        agendamento.setDataHora(LocalDateTime.now().minusDays(1));

        assertThrows(RegraNegocioException.class, () -> validador.validar(agendamento));
    }

    @Test
    void naoDeveLancar_quandoDataEstiverNoFuturo() {
        Agendamento agendamento = new Agendamento();
        agendamento.setDataHora(LocalDateTime.now().plusDays(1));

        assertDoesNotThrow(() -> validador.validar(agendamento));
    }
}
