package com.fluxbarbearia.api.dtos;

import com.fluxbarbearia.api.models.User;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        Integer pontosFidelidade
) {
    public UsuarioResponseDTO(User usuario) {
        this(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPontosFidelidade() != null ? usuario.getPontosFidelidade() : 0
        );
    }
}
