package com.fluxbarbearia.api.exceptions;

public class EntidadeNaoEncontradaException extends RuntimeException {

    private final String nomeEntidade;

    public EntidadeNaoEncontradaException(String mensagem) {
        super(mensagem);
        this.nomeEntidade = "Entidade";
    }

    public EntidadeNaoEncontradaException(String nomeEntidade, Long id) {
        super("%s não encontrado(a) com id %d.".formatted(nomeEntidade, id));
        this.nomeEntidade = nomeEntidade;
    }

    public String getNomeEntidade() {
        return nomeEntidade;
    }
}
