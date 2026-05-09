package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.dtos.AgendamentoRequestDTO;
import com.fluxbarbearia.api.dtos.AgendamentoResumoDTO;
import com.fluxbarbearia.api.dtos.AgendamentoResponseDTO;
import com.fluxbarbearia.api.dtos.CancelamentoAgendamentoDTO;
import com.fluxbarbearia.api.models.User;
import com.fluxbarbearia.api.services.AgendamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter; // Novo Import
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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

    @Operation(summary = "Lista todos os agendamentos (paginado)", description = "Interface simplificada para teste.")
    @GetMapping
    public ResponseEntity<Page<AgendamentoResumoDTO>> listarTodos(
            @Parameter(hidden = true) // Esconde os campos de page, size e sort no Swagger
            @PageableDefault(size = 20, sort = "dataHora", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(agendamentoService.listarTodosOrdenadosPorData(pageable));
    }

    @Operation(summary = "Lista agendamentos do usuário logado (paginado)")
    @GetMapping("/meus-agendamentos")
    public ResponseEntity<Page<AgendamentoResumoDTO>> listarMeusAgendamentos(
            @AuthenticationPrincipal User logado,
            @Parameter(hidden = true) // Esconde aqui também
            @PageableDefault(size = 20, sort = "dataHora", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(agendamentoService.listarPorUsuario(logado.getId(), pageable));
    }

    @Operation(summary = "Conclui agendamento e credita pontos de fidelidade")
    @PostMapping("/{id}/concluir")
    public ResponseEntity<Void> concluir(@PathVariable Long id) {
        agendamentoService.concluirAgendamento(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(
            @PathVariable Long id,
            @Valid @RequestBody CancelamentoAgendamentoDTO corpo,
            @AuthenticationPrincipal User logado
    ) {
        agendamentoService.cancelarAgendamento(id, corpo.motivoCancelamento(), logado);
        return ResponseEntity.noContent().build();
    }
}