package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.dtos.ProfissionalResponseDTO;
import com.fluxbarbearia.api.exceptions.EntidadeNaoEncontradaException;
import com.fluxbarbearia.api.models.Profissional;
import com.fluxbarbearia.api.repositories.ProfissionalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfissionalService {

    private final ProfissionalRepository profissionalRepository;

    public ProfissionalService(ProfissionalRepository profissionalRepository) {
        this.profissionalRepository = profissionalRepository;
    }

    @Transactional
    public Profissional salvarProfissional(Profissional profissional) {
        if (profissional.getAtivo() == null) {
            profissional.setAtivo(true);
        }
        return profissionalRepository.save(profissional);
    }

    @Transactional(readOnly = true)
    public List<ProfissionalResponseDTO> listarTodos() {
        return profissionalRepository.findAllByAtivoTrueOrderByNomeAsc().stream()
                .map(ProfissionalResponseDTO::new)
                .toList();
    }

    /**
     * Remoção lógica: não apaga linhas referenciadas por agendamentos (integridade).
     * Se existir histórico vinculado, apenas desativa o cadastro.
     */
    @Transactional
    public void desativar(Long id) {
        Profissional profissional = profissionalRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Profissional", id));
        profissional.setAtivo(false);
        profissionalRepository.save(profissional);
    }
}
