package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.models.Servico;
import com.fluxbarbearia.api.repositories.ServicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ServicoService {

    @Autowired
    private ServicoRepository servicoRepository;

    public Servico salvarServico(Servico servico) {
        // Aqui você pode adicionar lógica de criptografia de senha no futuro
        return servicoRepository.save(servico);
    }
}