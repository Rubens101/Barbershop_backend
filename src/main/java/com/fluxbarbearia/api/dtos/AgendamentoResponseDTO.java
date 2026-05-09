package com.fluxbarbearia.api.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fluxbarbearia.api.models.Agendamento;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class AgendamentoResponseDTO {
    private Long id;

    @Schema(type = "string", pattern = "dd/MM/yyyy HH:mm", example = "15/05/2026 14:30") // ADICIONE AQUI
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime dataHora;
    private String status;
    private String nomeCliente;
    private String nomeProfissional;
    private String nomeServico;
    private Double precoServico;

    // Construtor que transforma a Entidade em DTO
    public AgendamentoResponseDTO(Agendamento agendamento) {
        this.id = agendamento.getId();
        this.dataHora = agendamento.getDataHora();
        this.status = agendamento.getStatus();
        this.nomeCliente = agendamento.getUsuario().getNome();
        this.nomeProfissional = agendamento.getProfissional().getNome();
        this.nomeServico = agendamento.getServico().getNome();
        this.precoServico = agendamento.getServico().getPreco();
    }
}