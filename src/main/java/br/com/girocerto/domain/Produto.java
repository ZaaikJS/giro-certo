package br.com.girocerto.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Produto(
        Long id,
        String codigoBarras,
        String nome,
        String categoria,
        String unidade,
        BigDecimal custo,
        BigDecimal preco,
        BigDecimal saldo,
        BigDecimal estoqueMinimo,
        LocalDate validade,
        boolean ativo) {

    public boolean permiteFracao() {
        return "KG".equals(unidade);
    }
}
