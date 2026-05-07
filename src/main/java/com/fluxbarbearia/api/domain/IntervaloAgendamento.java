package com.fluxbarbearia.api.domain;

import java.time.LocalDateTime;

/**
 * Helpers para verificar sobreposição de intervalos de agendamento.
 */
public final class IntervaloAgendamento {

    private IntervaloAgendamento() {
    }

    /**
     * Dois intervalos [início, início + duração) se sobrepõem se há intersecção estrita ou contígua
     * (contíguios não conflitam: fim == início seguinte permite encaixe em sequência).
     */
    public static boolean sobrepõe(LocalDateTime inicioA, int minutosA, LocalDateTime inicioB, int minutosB) {
        LocalDateTime fimA = inicioA.plusMinutes(minutosA);
        LocalDateTime fimB = inicioB.plusMinutes(minutosB);
        return inicioA.isBefore(fimB) && fimA.isAfter(inicioB);
    }
}
