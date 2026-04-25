package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.models.Agendamento;
import com.fluxbarbearia.api.models.User;
import com.fluxbarbearia.api.repositories.AgendamentoRepository;
import com.fluxbarbearia.api.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgendamentoService {

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Agendamento criarAgendamento(Agendamento agendamento) {
        agendamento.setStatus("PENDENTE");
        return agendamentoRepository.save(agendamento);
    }

    @Transactional
    public void concluirAgendamento(Long agendamentoId) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new RuntimeException("Agendamento não encontrado"));

        agendamento.setStatus("CONCLUIDO");
        
        // Regra de Fidelidade: Ganha 10 pontos por corte
        User usuario = agendamento.getUsuario();
        usuario.setPontosFidelidade(usuario.getPontosFidelidade() + 10);
        
        userRepository.save(usuario);
        agendamentoRepository.save(agendamento);
    }
}