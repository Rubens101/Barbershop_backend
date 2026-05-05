package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.models.Unidade;
import com.fluxbarbearia.api.services.UnidadeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/unidade")
public class UnidadeController {
 
    @Autowired
    private UnidadeService unidadeService;

    @PostMapping("/cadastro")
    @PreAuthorize("hasAnyRole('ADMIN','BARBEIRO')")
    public ResponseEntity<Unidade> cadastrar(@RequestBody Unidade unidade) {
        Unidade novoUnidade = unidadeService.salvarUnidade(unidade);
        return ResponseEntity.ok(novoUnidade);
    }
    
}
