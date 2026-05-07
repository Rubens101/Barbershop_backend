package com.fluxbarbearia.api.services.validacoes;

import com.fluxbarbearia.api.domain.IntervaloAgendamento;
import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.Agendamento;
import com.fluxbarbearia.api.repositories.AgendamentoRepository;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Order(5)
public class ValidadorConflitoHorario implements ValidadorAgendamento {

    private final AgendamentoRepository repository;

    public ValidadorConflitoHorario(AgendamentoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(Agendamento agendamento) {
        LocalDateTime inicioPedido = agendamento.getDataHora();
        int duracaoPedido = agendamento.getDuracaoMinutosSnapshot();
        LocalDateTime diaInicio = inicioPedido.toLocalDate().atStartOfDay();
        LocalDateTime diaFim = inicioPedido.toLocalDate().plusDays(1).atStartOfDay();

        var outros = repository.findAtivosPorProfissionalNoDia(
                agendamento.getProfissional().getId(),
                diaInicio,
                diaFim);

        Long idPedido = agendamento.getId();
        for (Agendamento o : outros) {
            if (idPedido != null && idPedido.equals(o.getId())) {
                continue;
            }
            int durOutro = o.getDuracaoMinutosSnapshot() != null ? o.getDuracaoMinutosSnapshot() : 30;
            if (IntervaloAgendamento.sobrepõe(inicioPedido, duracaoPedido, o.getDataHora(), durOutro)) {
                throw new RegraNegocioException("O profissional já possui um agendamento que conflita com esse horário.");
            }
        }
    }
}
