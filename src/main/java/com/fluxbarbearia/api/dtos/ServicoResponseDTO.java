package com.fluxbarbearia.api.dtos;

import com.fluxbarbearia.api.models.Servico;

public record ServicoResponseDTO(
        Long id,
        String nome,
        Double preco,
        Integer duracaoEmMinutos,
        String descricao
) {
    public ServicoResponseDTO(Servico servico) {
        this(
                servico.getId(),
                servico.getNome(),
                servico.getPreco(),
                servico.getDuracaoEmMinutos(),
                servico.getDescricao()
        );
    }
}
