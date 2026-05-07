package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.dtos.ServicoResponseDTO;
import com.fluxbarbearia.api.exceptions.EntidadeNaoEncontradaException;
import com.fluxbarbearia.api.models.Servico;
import com.fluxbarbearia.api.repositories.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicoService {

    private final ServicoRepository servicoRepository;

    public ServicoService(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    @Transactional
    public Servico salvarServico(Servico servico) {
        if (servico.getAtivo() == null) {
            servico.setAtivo(true);
        }
        return servicoRepository.save(servico);
    }

    @Transactional(readOnly = true)
    public List<ServicoResponseDTO> listarTodos() {
        return servicoRepository.findAllByAtivoTrueOrderByNomeAsc().stream()
                .map(ServicoResponseDTO::new)
                .toList();
    }

    @Transactional
    public void desativar(Long id) {
        Servico servico = servicoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Serviço", id));
        servico.setAtivo(false);
        servicoRepository.save(servico);
    }
}
