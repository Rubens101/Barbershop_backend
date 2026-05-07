package com.fluxbarbearia.api.services.validacoes;

import com.fluxbarbearia.api.domain.IntervaloAgendamento;
import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.Agendamento;
import com.fluxbarbearia.api.repositories.ProfissionalRepository;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
@Order(4)
public class ValidadorPausaAlmocoProfissional implements ValidadorAgendamento {

    private final ProfissionalRepository profissionalRepository;

    public ValidadorPausaAlmocoProfissional(ProfissionalRepository profissionalRepository) {
        this.profissionalRepository = profissionalRepository;
    }

    @Override
    public void validar(Agendamento agendamento) {
        var prof = profissionalRepository.findById(agendamento.getProfissional().getId())
                .orElseThrow(() -> new RegraNegocioException("Profissional não encontrado para validação de pausa."));

        int duracao = agendamento.getDuracaoMinutosSnapshot();
        LocalDateTime inicio = agendamento.getDataHora();
        var dia = inicio.toLocalDate();
        LocalDateTime inicioPausa = LocalDateTime.of(dia, prof.getPausaAlmocoInicio());
        LocalDateTime fimPausa = LocalDateTime.of(dia, prof.getPausaAlmocoFim());
        if (!fimPausa.isAfter(inicioPausa)) {
            return;
        }
        int minutosPausa = (int) Duration.between(inicioPausa, fimPausa).toMinutes();
        if (IntervaloAgendamento.sobrepõe(inicio, duracao, inicioPausa, minutosPausa)) {
            throw new RegraNegocioException(
                    "O horário solicitado coincide com a pausa/folga do profissional.");
        }
    }
}
