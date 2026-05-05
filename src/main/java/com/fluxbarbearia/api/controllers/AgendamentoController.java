package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.dtos.AgendamentoRequestDTO;
import com.fluxbarbearia.api.dtos.AgendamentoResponseDTO;
import com.fluxbarbearia.api.models.User;
import com.fluxbarbearia.api.services.AgendamentoService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    public AgendamentoController(AgendamentoService agendamentoService) {
        this.agendamentoService = agendamentoService;
    }

    @Operation(summary = "Cria um novo agendamento", description = "O cliente autenticado é sempre o titular; ignore qualquer id de usuário enviado por engano.")
    @PostMapping
    public ResponseEntity<AgendamentoResponseDTO> criar(
            @Valid @RequestBody AgendamentoRequestDTO dados,
            @AuthenticationPrincipal User logado
    ) {
        return ResponseEntity.ok(agendamentoService.criarAgendamento(dados, logado));
    }

    @Operation(summary = "Lista todos os agendamentos", description = "Restrito a administradores e barbeiros.")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','BARBEIRO')")
    public ResponseEntity<List<AgendamentoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(agendamentoService.listarTodosOrdenadosPorData());
    }

    @Operation(summary = "Lista agendamentos do usuário logado")
    @GetMapping("/meus-agendamentos")
    public ResponseEntity<List<AgendamentoResponseDTO>> listarMeusAgendamentos(@AuthenticationPrincipal User logado) {
        return ResponseEntity.ok(agendamentoService.listarPorUsuario(logado.getId()));
    }

    @Operation(summary = "Conclui agendamento e credita pontos de fidelidade")
    @PostMapping("/{id}/concluir")
    @PreAuthorize("hasAnyRole('ADMIN','BARBEIRO')")
    public ResponseEntity<Void> concluir(@PathVariable Long id) {
        agendamentoService.concluirAgendamento(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id, @AuthenticationPrincipal User logado) {
        agendamentoService.cancelarAgendamento(id, logado);
        return ResponseEntity.noContent().build();
    }
}
