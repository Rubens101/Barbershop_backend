package com.fluxbarbearia.api.services.validacoes;

import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.Agendamento;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorHorarioFuncionamentoTest {

    private final ValidadorHorarioFuncionamento validador = new ValidadorHorarioFuncionamento();

    @Test
    void deveLancarRegraNegocio_quandoDomingoServicoExtrapolaMeioDia() {
        Agendamento agendamento = new Agendamento();
        agendamento.setDuracaoMinutosSnapshot(120);
        // 2026-05-03 é domingo — 11:30 + 120 min passa das 12:00 permitidas ao domingo
        agendamento.setDataHora(LocalDateTime.of(2026, 5, 3, 11, 30));

        assertThrows(RegraNegocioException.class, () -> validador.validar(agendamento));
    }

    @Test
    void naoDeveLancar_quandoDomingoServicoCabenoHorarioDomingo() {
        Agendamento agendamento = new Agendamento();
        agendamento.setDuracaoMinutosSnapshot(30);
        agendamento.setDataHora(LocalDateTime.of(2026, 5, 3, 11, 0));

        assertDoesNotThrow(() -> validador.validar(agendamento));
    }

    @Test
    void naoDeveLancar_quandoSegundaCabenoHorarioCorrenteSemana() {
        Agendamento agendamento = new Agendamento();
        agendamento.setDuracaoMinutosSnapshot(30);
        agendamento.setDataHora(LocalDateTime.of(2026, 5, 4, 10, 0));

        assertDoesNotThrow(() -> validador.validar(agendamento));
    }

    @Test
    void deveLancarRegraNegocio_quandoSegSabServicoExtrapolaVinteHoras() {
        Agendamento agendamento = new Agendamento();
        agendamento.setDuracaoMinutosSnapshot(90);
        // 19:00 + 90 min vai além das 20:00
        agendamento.setDataHora(LocalDateTime.of(2026, 5, 4, 19, 0));

        assertThrows(RegraNegocioException.class, () -> validador.validar(agendamento));
    }
}
