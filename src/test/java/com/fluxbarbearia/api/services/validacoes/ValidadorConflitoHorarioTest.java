package com.fluxbarbearia.api.services.validacoes;

import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.Agendamento;
import com.fluxbarbearia.api.models.Profissional;
import com.fluxbarbearia.api.repositories.AgendamentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidadorConflitoHorarioTest {

    @Mock
    private AgendamentoRepository repository;

    @InjectMocks
    private ValidadorConflitoHorario validador;

    @Test
    void deveLancarRegraNegocio_quandoExistirConflito() {
        Profissional profissional = new Profissional();
        profissional.setId(7L);

        Agendamento agendamento = new Agendamento();
        agendamento.setProfissional(profissional);
        agendamento.setDuracaoMinutosSnapshot(30);
        LocalDateTime inicioPedido = LocalDateTime.now().plusDays(2).withHour(14).withMinute(0).withSecond(0).withNano(0);
        agendamento.setDataHora(inicioPedido);

        Agendamento existente = new Agendamento();
        existente.setId(98L);
        existente.setDataHora(inicioPedido);
        existente.setDuracaoMinutosSnapshot(45);

        when(repository.findAtivosPorProfissionalNoDia(eq(7L), any(), any()))
                .thenReturn(List.of(existente));

        assertThrows(RegraNegocioException.class, () -> validador.validar(agendamento));
    }

    @Test
    void naoDeveLancar_quandoNaoHouverConflito() {
        Profissional profissional = new Profissional();
        profissional.setId(7L);

        Agendamento agendamento = new Agendamento();
        agendamento.setProfissional(profissional);
        agendamento.setDuracaoMinutosSnapshot(30);
        LocalDateTime inicioPedido = LocalDateTime.now().plusDays(2).withHour(14).withMinute(0).withSecond(0).withNano(0);
        agendamento.setDataHora(inicioPedido);

        Agendamento outroHorario = new Agendamento();
        outroHorario.setId(99L);
        outroHorario.setDuracaoMinutosSnapshot(30);
        outroHorario.setDataHora(inicioPedido.plusMinutes(60));

        when(repository.findAtivosPorProfissionalNoDia(eq(7L), any(), any()))
                .thenReturn(List.of(outroHorario));

        assertDoesNotThrow(() -> validador.validar(agendamento));
    }
}
