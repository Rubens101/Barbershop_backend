package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.models.Servico;
import com.fluxbarbearia.api.services.ServicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/servico")
public class ServicoController{

    @Autowired
    private ServicoService profissionalService;

    @PostMapping("/cadastro")
    @PreAuthorize("hasAnyRole('ADMIN','BARBEIRO')")
    public ResponseEntity<Servico> cadastrar(@RequestBody Servico servico) {
        Servico novoServico = profissionalService.salvarServico(servico);
        return ResponseEntity.ok(novoServico);
    }
}