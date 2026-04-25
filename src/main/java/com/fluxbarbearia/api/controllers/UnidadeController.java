package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.models.Unidade;
import com.fluxbarbearia.api.services.UnidadeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/unidade")
public class UnidadeController {
 
    @Autowired
    private UnidadeService unidadeService;

    @PostMapping("/cadastro")
    public ResponseEntity<Unidade> cadastrar(@RequestBody Unidade unidade) {
        Unidade novoUnidade = unidadeService.salvarUnidade(unidade);
        return ResponseEntity.ok(novoUnidade);
    }
    
}
