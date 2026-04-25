package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.models.Profissional;
import com.fluxbarbearia.api.repositories.ProfissionalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProfissionalService {

    @Autowired
    private ProfissionalRepository profissionalRepository;

    public Profissional salvarProfissional(Profissional profissional) {
        // Aqui você pode adicionar lógica de criptografia de senha no futuro
        return profissionalRepository.save(profissional);
    }
}