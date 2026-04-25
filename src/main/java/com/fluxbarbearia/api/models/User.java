package com.fluxbarbearia.api.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users")
@Data // O Lombok cria os Getters e Setters sozinho
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senha;

    private String whatsapp;

    private String aniversario;

    private Integer pontosFidelidade = 0; // Para aquela barra de progresso que você tem no app
}