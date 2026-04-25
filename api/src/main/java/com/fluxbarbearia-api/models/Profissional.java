package com.fluxbarbearia.api.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "profissionais")
@Data
public class Profissional {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String cargo; // Ex: Barbeiro
}