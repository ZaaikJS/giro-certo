package br.com.girocerto.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProdutoForm {

    @NotBlank(message = "Informe o código de barras.")
    @Pattern(regexp = "^[0-9]{4,14}$", message = "Use de 4 a 14 dígitos, sem espaços ou letras.")
    @Size(max = 14, message = "O código deve ter no máximo 14 caracteres.")
    private String codigoBarras;

    @NotBlank(message = "Informe o nome do produto.")
    @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
    private String nome;

    @NotBlank(message = "Escolha uma categoria.")
    private String categoria = "RACAO";

    @Pattern(regexp = "UN|KG", message = "Escolha unidade UN ou KG.")
    private String unidade = "UN";

    @DecimalMin(value = "0.00", message = "O custo não pode ser negativo.")
    private BigDecimal custo = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "O preço não pode ser negativo.")
    private BigDecimal preco = BigDecimal.ZERO;

    @DecimalMin(value = "0.000", message = "O saldo inicial não pode ser negativo.")
    private BigDecimal saldoInicial = BigDecimal.ZERO;

    @DecimalMin(value = "0.000", message = "O estoque mínimo não pode ser negativo.")
    private BigDecimal estoqueMinimo = BigDecimal.ZERO;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate validade;

    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getUnidade() {
        return unidade;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public BigDecimal getCusto() {
        return custo;
    }

    public void setCusto(BigDecimal custo) {
        this.custo = custo;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public void setSaldoInicial(BigDecimal saldoInicial) {
        this.saldoInicial = saldoInicial;
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(BigDecimal estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public void setValidade(LocalDate validade) {
        this.validade = validade;
    }

    public boolean isValidadeObrigatoria() {
        return "MEDICAMENTO".equals(categoria) || "PETISCO".equals(categoria);
    }
}
