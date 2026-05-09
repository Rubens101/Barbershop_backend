package com.fluxbarbearia.api.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String senha;

    private String whatsapp;

    private String aniversario;

    private Integer pontosFidelidade = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @ColumnDefault("'CLIENTE'")
    private PerfilUsuario perfil = PerfilUsuario.CLIENTE;

    /** Perfil de negócio (ex.: barbeiros). Clientes costumam deixar em branco. */
    private String especialidade;

    @Column(nullable = false)
    @ColumnDefault("true")
    private Boolean ativo = true;

    @Column(nullable = false, precision = 12, scale = 2)
    @ColumnDefault("0")
    private BigDecimal saldoDevedor = BigDecimal.ZERO;

    @PrePersist
    public void prePersist() {
        if (perfil == null) {
            perfil = PerfilUsuario.CLIENTE;
        }
        if (pontosFidelidade == null) {
            pontosFidelidade = 0;
        }
        if (ativo == null) {
            ativo = true;
        }
        if (saldoDevedor == null) {
            saldoDevedor = BigDecimal.ZERO;
        }
        if (perfil == PerfilUsuario.BARBEIRO && (especialidade == null || especialidade.isBlank())) {
            especialidade = "Barbeiro";
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
    }

    @Override
    public String getPassword() {
        return this.senha;
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Única regra de habilitação: o flag persistido {@code ativo}. {@code null} é tratado como inativo.
     */
    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(ativo);
    }
}