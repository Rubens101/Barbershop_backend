package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.models.*;
import com.fluxbarbearia.api.repositories.*;
import com.fluxbarbearia.api.dtos.AgendamentoResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.List;

@Service
public class AgendamentoService {

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfissionalRepository profissionalRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Transactional
    public AgendamentoResponseDTO criarAgendamento(Agendamento agendamento) {
        // MUDANÇA 1: Impedir agendamentos no passado
        if (agendamento.getDataHora().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Não é possível realizar um agendamento para uma data ou hora que já passou!");
        }

        LocalDateTime inicioBusca = agendamento.getDataHora().minusMinutes(29);
        LocalDateTime fimBusca = agendamento.getDataHora().plusMinutes(29);

        var conflito = agendamentoRepository.verificarConflito(
                agendamento.getProfissional().getId(), 
                inicioBusca, 
                fimBusca
        );

        if (conflito.isPresent()) {
            throw new RuntimeException("Já existe um agendamento para este profissional em um horário muito próximo!");
        }

        User usuario = userRepository.findById(agendamento.getUsuario().getId())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        Profissional profissional = profissionalRepository.findById(agendamento.getProfissional().getId())
                .orElseThrow(() -> new RuntimeException("Profissional não encontrado"));

        Servico servico = servicoRepository.findById(agendamento.getServico().getId())
                .orElseThrow(() -> new RuntimeException("Serviço não encontrado"));

        Unidade unidade = unidadeRepository.findById(agendamento.getUnidade().getId())
                .orElseThrow(() -> new RuntimeException("Unidade não encontrada"));

        agendamento.setUsuario(usuario);
        agendamento.setProfissional(profissional);
        agendamento.setServico(servico);
        agendamento.setUnidade(unidade);
        agendamento.setStatus("PENDENTE");

        Agendamento salvo = agendamentoRepository.save(agendamento); 
        return new AgendamentoResponseDTO(salvo); 
    }

    @Transactional
    public void concluirAgendamento(Long agendamentoId) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new RuntimeException("Agendamento não encontrado"));

        // MUDANÇA 2: Evitar que concluam algo que já foi cancelado
        if ("CANCELADO".equals(agendamento.getStatus())) {
            throw new RuntimeException("Não é possível concluir um agendamento que foi cancelado!");
        }

        agendamento.setStatus("CONCLUIDO");
        
        User usuario = agendamento.getUsuario();
        
        // MUDANÇA 3: Proteção contra NullPointerException nos pontos
        // Se o usuário for novo e os pontos estiverem null, inicializa com 0
        Integer pontosAtuais = usuario.getPontosFidelidade() != null ? usuario.getPontosFidelidade() : 0;
        usuario.setPontosFidelidade(pontosAtuais + 10);
        
        userRepository.save(usuario);
        agendamentoRepository.save(agendamento);
    }

    @Transactional
    public void cancelarAgendamento(Long agendamentoId) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new RuntimeException("Agendamento não encontrado"));

        if ("CONCLUIDO".equals(agendamento.getStatus())) {
            throw new RuntimeException("Não é possível cancelar um agendamento já concluído!");
        }

        agendamento.setStatus("CANCELADO");
        agendamentoRepository.save(agendamento);
    }

    public List<AgendamentoResponseDTO> listarPorUsuario(Long usuarioId) {
        return agendamentoRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(AgendamentoResponseDTO::new)
                .collect(Collectors.toList());
    }
}