package com.fluxbarbearia.api.models;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.ColumnDefault;
import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "agendamentos",
        indexes = {
                @Index(name = "idx_agendamento_data_hora", columnList = "data_hora"),
                @Index(name = "idx_agendamento_status", columnList = "status")
        }
)
@Data
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(type = "string", pattern = "dd/MM/yyyy HH:mm", example = "15/05/2026 14:30")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm")
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private User usuario;

    @ManyToOne
    @JoinColumn(name = "profissional_id", nullable = false)
    private Profissional profissional;

    @ManyToOne
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    @ManyToOne
    @JoinColumn(name = "unidade_id", nullable = false)
    private Unidade unidade;

    @Column(nullable = false, length = 48)
    private String status;

    /** Cópia da duração do serviço no momento do agendamento (conflitos e folga). */
    @Column(name = "duracao_minutos_snapshot", nullable = false)
    @ColumnDefault("30")
    private Integer duracaoMinutosSnapshot = 30;

    @Column(name = "motivo_cancelamento", columnDefinition = "text")
    private String motivoCancelamento;

    @PrePersist
    public void prePersistAgendamento() {
        if (status == null || status.isBlank()) {
            status = "PENDENTE";
        }
    }
}
