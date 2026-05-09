package com.fluxbarbearia.api.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.annotations.ColumnDefault;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalTime;

@Entity
@Table(name = "profissionais")
@Data
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do profissional é obrigatório.")
    @Column(nullable = false)
    private String nome;

    /** Mantido por compatibilidade; preenchido automaticamente no cadastro se omitido. */
    private String cargo;

    /** Especialidade exibida ao cliente (ex.: Barba, Corte). */
    private String especialidade;

    private String fotoUrl;

    @Column(nullable = false)
    @ColumnDefault("true")
    private Boolean ativo = true;

    @Schema(type = "string", example = "12:00:00")
    @Column(nullable = false, name = "pausa_almoco_inicio")
    private LocalTime pausaAlmocoInicio = LocalTime.of(12, 0);

    @Schema(type = "string", example = "13:00:00")
    @Column(nullable = false, name = "pausa_almoco_fim")
    private LocalTime pausaAlmocoFim = LocalTime.of(13, 0);

    @PrePersist
    public void prePersistProfissional() {
        if (ativo == null) {
            ativo = true;
        }
        if (pausaAlmocoInicio == null) {
            pausaAlmocoInicio = LocalTime.of(12, 0);
        }
        if (pausaAlmocoFim == null) {
            pausaAlmocoFim = LocalTime.of(13, 0);
        }
        if (cargo == null || cargo.isBlank()) {
            cargo = "Profissional";
        }
    }
}
