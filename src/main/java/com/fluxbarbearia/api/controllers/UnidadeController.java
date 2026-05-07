package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.dtos.UnidadeResponseDTO;
import com.fluxbarbearia.api.models.Unidade;
import com.fluxbarbearia.api.services.UnidadeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/unidade")
public class UnidadeController {

    private final UnidadeService unidadeService;

    public UnidadeController(UnidadeService unidadeService) {
        this.unidadeService = unidadeService;
    }

    @GetMapping
    public ResponseEntity<List<UnidadeResponseDTO>> listarTodos() {
        return ResponseEntity.ok(unidadeService.listarTodos());
    }

    @PostMapping("/cadastro")
    @PreAuthorize("hasAnyRole('ADMIN','BARBEIRO')")
    public ResponseEntity<Unidade> cadastrar(@RequestBody @Valid Unidade unidade) {
        Unidade novaUnidade = unidadeService.salvarUnidade(unidade);
        return ResponseEntity.ok(novaUnidade);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        unidadeService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
