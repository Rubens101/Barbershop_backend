package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.dtos.ProfissionalResponseDTO;
import com.fluxbarbearia.api.models.Profissional;
import com.fluxbarbearia.api.services.ProfissionalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profissionais")
public class ProfissionalController {

    private final ProfissionalService profissionalService;

    public ProfissionalController(ProfissionalService profissionalService) {
        this.profissionalService = profissionalService;
    }

    @GetMapping
    public ResponseEntity<List<ProfissionalResponseDTO>> listarTodos() {
        return ResponseEntity.ok(profissionalService.listarTodos());
    }

    @PostMapping("/cadastro")
    @PreAuthorize("hasAnyRole('ADMIN','BARBEIRO')")
    public ResponseEntity<Profissional> cadastrar(@RequestBody @Valid Profissional profissional) {
        Profissional novoProfissional = profissionalService.salvarProfissional(profissional);
        return ResponseEntity.ok(novoProfissional);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        profissionalService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
