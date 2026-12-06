package br.com.girocerto.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Alerta(
        Long id,
        Long produtoId,
        String produtoNome,
        String tipo,
        String status,
        BigDecimal saldo,
        BigDecimal estoqueMinimo,
        LocalDate validade,
        LocalDateTime geradoEm,
        LocalDateTime resolvidoEm) {

    public boolean isRuptura() {
        return "RUPTURA".equals(tipo);
    }

    public boolean isVencimento() {
        return "VALIDADE".equals(tipo);
    }

    public boolean isRisco() {
        return "RISCO".equals(tipo);
    }

    public long diasParaVencer() {
        return validade == null ? 0 : java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), validade);
    }

    public String prioridade() {
        return isRuptura() ? "Prioridade alta" : "Prioridade média";
    }
}
