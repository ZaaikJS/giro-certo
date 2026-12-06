package br.com.girocerto.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Alerta(
        Long id,
        Long produtoId,
        String produtoNome,
        TipoAlerta tipo,
        String status,
        BigDecimal saldo,
        BigDecimal estoqueMinimo,
        LocalDate validade,
        LocalDateTime geradoEm,
        LocalDateTime resolvidoEm) {

    public boolean isRuptura() {
        return tipo == TipoAlerta.RUPTURA;
    }

    public boolean isVencimento() {
        return tipo == TipoAlerta.VALIDADE;
    }

    public boolean isRisco() {
        return tipo == TipoAlerta.RISCO;
    }

    public long diasParaVencer() {
        return validade == null ? 0 : java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), validade);
    }

    public String prioridade() {
        return isRuptura() ? "Prioridade alta" : "Prioridade média";
    }
}
