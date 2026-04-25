package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.models.Agendamento;
import com.fluxbarbearia.api.services.AgendamentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    @Autowired
    private AgendamentoService agendamentoService;

    @PostMapping
    public ResponseEntity<Agendamento> criar(@RequestBody Agendamento agendamento) {
        return ResponseEntity.ok(agendamentoService.criarAgendamento(agendamento));
    }

    @PostMapping("/{id}/concluir")
    public ResponseEntity<Void> concluir(@PathVariable Long id) {
        agendamentoService.concluirAgendamento(id);
        return ResponseEntity.ok().build();
    }
}