package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.dtos.UnidadeResponseDTO;
import com.fluxbarbearia.api.exceptions.EntidadeNaoEncontradaException;
import com.fluxbarbearia.api.models.Unidade;
import com.fluxbarbearia.api.repositories.UnidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UnidadeService {

    private final UnidadeRepository unidadeRepository;

    public UnidadeService(UnidadeRepository unidadeRepository) {
        this.unidadeRepository = unidadeRepository;
    }

    @Transactional
    public Unidade salvarUnidade(Unidade unidade) {
        if (unidade.getAtivo() == null) {
            unidade.setAtivo(true);
        }
        return unidadeRepository.save(unidade);
    }

    @Transactional(readOnly = true)
    public List<UnidadeResponseDTO> listarTodos() {
        return unidadeRepository.findAllByAtivoTrueOrderByNomeAsc().stream()
                .map(UnidadeResponseDTO::new)
                .toList();
    }

    @Transactional
    public void desativar(Long id) {
        Unidade unidade = unidadeRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Unidade", id));
        unidade.setAtivo(false);
        unidadeRepository.save(unidade);
    }
}
