package com.fluxbarbearia.api.dtos;

import com.fluxbarbearia.api.models.Profissional;

public record ProfissionalResponseDTO(
        Long id,
        String nome,
        String especialidade,
        String fotoUrl
) {
    public ProfissionalResponseDTO(Profissional profissional) {
        this(
                profissional.getId(),
                profissional.getNome(),
                especialidadeDe(profissional),
                profissional.getFotoUrl()
        );
    }

    private static String especialidadeDe(Profissional p) {
        if (p.getEspecialidade() != null && !p.getEspecialidade().isBlank()) {
            return p.getEspecialidade();
        }
        return p.getCargo();
    }
}
