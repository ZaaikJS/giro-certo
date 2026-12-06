package br.com.girocerto.domain;

/**
 * Tipos de alerta gerados pelo estoque.
 */
public enum TipoAlerta {
    RUPTURA,
    RISCO,
    VALIDADE;

    public static TipoAlerta de(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valueOf(valor.trim().toUpperCase());
    }
}
