package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.models.Unidade;
import com.fluxbarbearia.api.repositories.UnidadeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UnidadeService {
    
    @Autowired
    private UnidadeRepository unidadeRepository;

    public Unidade salvarUnidade(Unidade unidade) {
        return unidadeRepository.save(unidade);
    }
}
