package com.fluxbarbearia.api.services.validacoes;

import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.Agendamento;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
@Order(3)
public class ValidadorHorarioFuncionamento implements ValidadorAgendamento {

    private static final LocalTime ABERTURA_PADRAO = LocalTime.of(8, 0);
    private static final LocalTime FECHAMENTO_SEG_SAB = LocalTime.of(20, 0);
    private static final LocalTime FECHAMENTO_DOM = LocalTime.of(12, 0);

    @Override
    public void validar(Agendamento agendamento) {
        LocalDateTime inicio = agendamento.getDataHora();
        int duracao = agendamento.getDuracaoMinutosSnapshot();
        LocalDateTime fim = inicio.plusMinutes(duracao);

        if (!inicio.toLocalDate().equals(fim.toLocalDate())) {
            throw new RegraNegocioException("O serviço não pode atravessar a meia-noite no mesmo agendamento.");
        }

        DayOfWeek dia = inicio.getDayOfWeek();
        LocalTime fecha = dia == DayOfWeek.SUNDAY ? FECHAMENTO_DOM : FECHAMENTO_SEG_SAB;

        LocalTime tin = inicio.toLocalTime();
        LocalTime tf = fim.toLocalTime();

        if (tin.isBefore(ABERTURA_PADRAO)) {
            throw horarioExc(dia);
        }
        if (tf.isAfter(fecha)) {
            throw horarioExc(dia);
        }
    }

    private static RegraNegocioException horarioExc(DayOfWeek dia) {
        String msg = dia == DayOfWeek.SUNDAY
                ? "Fora do horário de funcionamento aos domingos (08h às 12h)."
                : "Fora do horário de funcionamento de segunda a sábado (08h às 20h).";
        return new RegraNegocioException(msg);
    }
}
