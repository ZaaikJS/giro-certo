package br.com.girocerto.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class MovimentacaoForm {

    @NotBlank(message = "Leia ou digite o código de barras.")
    @Size(max = 14, message = "O código deve ter no máximo 14 caracteres.")
    private String codigoBarras;

    @Pattern(regexp = "ENTRADA|SAIDA|AJUSTE", message = "Escolha entrada, saída ou ajuste.")
    private String tipo = "SAIDA";

    @NotNull(message = "Informe a quantidade.")
    @DecimalMin(value = "0.001", message = "A quantidade deve ser maior que zero.")
    private BigDecimal quantidade = BigDecimal.ONE;

    private BigDecimal saldoContado;

    @Size(max = 200, message = "A justificativa deve ter no máximo 200 caracteres.")
    private String observacao;

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getSaldoContado() {
        return saldoContado;
    }

    public void setSaldoContado(BigDecimal saldoContado) {
        this.saldoContado = saldoContado;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
