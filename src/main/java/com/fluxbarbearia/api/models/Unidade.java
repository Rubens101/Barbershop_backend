package com.fluxbarbearia.api.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "unidades")
@Data
public class Unidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome da unidade é obrigatório.")
    @Column(nullable = false)
    private String nome;

    @NotBlank(message = "O endereço é obrigatório.")
    @Column(nullable = false, columnDefinition = "text")
    private String endereco;

    private String telefone;

    @Column(nullable = false)
    @ColumnDefault("true")
    private Boolean ativo = true;

    @PrePersist
    public void prePersistUnidade() {
        if (ativo == null) {
            ativo = true;
        }
    }
}
