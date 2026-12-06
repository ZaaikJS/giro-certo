package br.com.girocerto.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Movimento(
        Long id,
        Long produtoId,
        String tipo,
        BigDecimal quantidade,
        BigDecimal saldoApos,
        String origem,
        Long usuarioId,
        String observacao,
        LocalDateTime criadoEm) {
}
