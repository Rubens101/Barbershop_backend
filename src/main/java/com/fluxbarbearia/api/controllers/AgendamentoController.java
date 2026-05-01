package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.dtos.AgendamentoResponseDTO;
import com.fluxbarbearia.api.models.Agendamento;
import com.fluxbarbearia.api.services.AgendamentoService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List; // Import necessário para as listas

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    @Autowired
    private AgendamentoService agendamentoService;

    // Criar novo agendamento
    @Operation(summary = "Cria um novo agendamento", description = "Valida conflitos de horário e retorna os dados formatados.")
    @PostMapping
    public ResponseEntity<AgendamentoResponseDTO> criar(@Valid @RequestBody Agendamento agendamento) {
        return ResponseEntity.ok(agendamentoService.criarAgendamento(agendamento));
    }

    // Listar agendamentos de um usuário específico
    @Operation(summary = "Lista agendamentos por usuário", description = "Retorna o histórico completo de um cliente específico.")
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<AgendamentoResponseDTO>> listarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(agendamentoService.listarPorUsuario(usuarioId));
    }

    // Concluir um agendamento (Geralmente usado pelo barbeiro)
    @PostMapping("/{id}/concluir")
    public ResponseEntity<Void> concluir(@PathVariable Long id) {
        agendamentoService.concluirAgendamento(id);
        return ResponseEntity.ok().build();
    }

    // Cancelar um agendamento (Pode ser usado pelo cliente ou barbeiro)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        agendamentoService.cancelarAgendamento(id);
        return ResponseEntity.noContent().build(); // Retorna 204 (Sucesso, sem conteúdo)
    }
}