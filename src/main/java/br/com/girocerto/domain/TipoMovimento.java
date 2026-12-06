package br.com.girocerto.domain;

/**
 * Tipos de movimentacao aceitos pelo sistema.
 * Substitui as strings soltas que estavam espalhadas em controller e servico,
 * deixando o compilador responsavel por impedir valor invalido.
 */
public enum TipoMovimento {
    ENTRADA,
    SAIDA,
    AJUSTE;

    public static TipoMovimento de(String valor) {
        if (valor == null || valor.isBlank()) {
            return SAIDA;
        }
        try {
            return valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tipo de movimentação inválido: " + valor);
        }
    }
}
