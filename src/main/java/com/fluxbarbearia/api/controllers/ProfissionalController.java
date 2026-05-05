package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.models.Profissional;
import com.fluxbarbearia.api.services.ProfissionalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profissionais")
public class ProfissionalController{

    @Autowired
    private ProfissionalService profissionalService;

    @PostMapping("/cadastro")
    @PreAuthorize("hasAnyRole('ADMIN','BARBEIRO')")
    public ResponseEntity<Profissional> cadastrar(@RequestBody Profissional profissional) {
        Profissional novoProfissional = profissionalService.salvarProfissional(profissional);
        return ResponseEntity.ok(novoProfissional);
    }
}