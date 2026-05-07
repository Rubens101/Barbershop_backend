package com.fluxbarbearia.api.dtos;

import com.fluxbarbearia.api.models.Unidade;

public record UnidadeResponseDTO(
        Long id,
        String nome,
        String endereco,
        String telefone
) {
    public UnidadeResponseDTO(Unidade unidade) {
        this(
                unidade.getId(),
                unidade.getNome(),
                unidade.getEndereco(),
                unidade.getTelefone()
        );
    }
}
