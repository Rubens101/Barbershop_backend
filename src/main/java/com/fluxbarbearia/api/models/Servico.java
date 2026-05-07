package com.fluxbarbearia.api.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "servicos")
@Data
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do serviço é obrigatório.")
    @Column(nullable = false)
    private String nome;

    @NotBlank(message = "A descrição é obrigatória.")
    @Column(nullable = false, columnDefinition = "text")
    private String descricao;

    @NotNull(message = "O preço é obrigatório.")
    @DecimalMin(value = "0.0", inclusive = true, message = "O preço deve ser maior ou igual a zero.")
    @Column(nullable = false)
    private Double preco;

    @NotNull(message = "A duração em minutos é obrigatória.")
    @Positive(message = "A duração deve ser maior que zero.")
    @Column(nullable = false)
    private Integer duracaoEmMinutos;

    @Column(nullable = false)
    @ColumnDefault("true")
    private Boolean ativo = true;

    @PrePersist
    public void prePersistServico() {
        if (ativo == null) {
            ativo = true;
        }
    }
}
