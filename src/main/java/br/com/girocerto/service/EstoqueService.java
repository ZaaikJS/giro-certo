package br.com.girocerto.service;

import br.com.girocerto.domain.Produto;
import br.com.girocerto.domain.TipoMovimento;
import br.com.girocerto.repository.MovimentoRepository;
import br.com.girocerto.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class EstoqueService {

    private final ProdutoRepository produtos;
    private final MovimentoRepository movimentos;
    private final AlertaService alertas;

    public EstoqueService(ProdutoRepository produtos, MovimentoRepository movimentos, AlertaService alertas) {
        this.produtos = produtos;
        this.movimentos = movimentos;
        this.alertas = alertas;
    }

    @Transactional
    public BigDecimal registrarSaida(long produtoId, BigDecimal quantidade, long usuarioId, String origem) {
        Produto produto = carregar(produtoId);
        validarQuantidade(produto, quantidade);

        BigDecimal saldoAtual = produtos.saldoAtual(produtoId);
        if (quantidade.compareTo(saldoAtual) > 0) {
            throw new RegraNegocioException(
                    "Saldo insuficiente: disponível " + formatar(saldoAtual)
                            + ". Registre uma entrada ou corrija a quantidade.");
        }

        BigDecimal novoSaldo = saldoAtual.subtract(quantidade).setScale(3, RoundingMode.HALF_UP);
        movimentos.inserir(produtoId, TipoMovimento.SAIDA, quantidade, novoSaldo,
                origemOuPadrao(origem, "PDV"), usuarioId, null);
        produtos.atualizarSaldo(produtoId, novoSaldo);
        alertas.sincronizarPorSaldo(produto, novoSaldo);
        return novoSaldo;
    }

    @Transactional
    public BigDecimal registrarEntrada(long produtoId, BigDecimal quantidade, long usuarioId, String origem) {
        Produto produto = carregar(produtoId);
        validarQuantidade(produto, quantidade);

        BigDecimal saldoAtual = produtos.saldoAtual(produtoId);
        BigDecimal novoSaldo = saldoAtual.add(quantidade).setScale(3, RoundingMode.HALF_UP);
        movimentos.inserir(produtoId, TipoMovimento.ENTRADA, quantidade, novoSaldo,
                origemOuPadrao(origem, "COMPRA"), usuarioId, null);
        produtos.atualizarSaldo(produtoId, novoSaldo);
        alertas.resolverPorSaldo(produtoId, novoSaldo, produto.estoqueMinimo());
        return novoSaldo;
    }

    @Transactional
    public BigDecimal registrarAjuste(long produtoId, BigDecimal saldoContado, long usuarioId, String observacao) {
        Produto produto = carregar(produtoId);
        if (saldoContado == null || saldoContado.compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraNegocioException("O saldo contado não pode ser negativo.");
        }
        if (observacao == null || observacao.isBlank()) {
            throw new RegraNegocioException("Informe a justificativa do ajuste de inventário.");
        }

        BigDecimal saldoAtual = produtos.saldoAtual(produtoId);
        BigDecimal diferenca = saldoContado.subtract(saldoAtual).abs();
        TipoMovimento tipo = saldoContado.compareTo(saldoAtual) >= 0 ? TipoMovimento.ENTRADA : TipoMovimento.SAIDA;

        if (diferenca.compareTo(BigDecimal.ZERO) > 0) {
            movimentos.inserir(produtoId, tipo, diferenca, saldoContado, "INVENTARIO", usuarioId,
                    "AJUSTE: " + observacao.trim());
        }
        produtos.atualizarSaldo(produtoId, saldoContado);
        alertas.sincronizarPorSaldo(produto, saldoContado);
        return saldoContado;
    }

    private Produto carregar(long produtoId) {
        return produtos.porId(produtoId)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado."));
    }

    private void validarQuantidade(Produto produto, BigDecimal quantidade) {
        if (quantidade == null || quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        }
        if (!produto.permiteFracao() && quantidade.stripTrailingZeros().scale() > 0) {
            throw new RegraNegocioException(
                    "Este produto é vendido por unidade fechada. Use quantidade inteira, como 1.");
        }
    }

    private String origemOuPadrao(String origem, String padrao) {
        return origem == null || origem.isBlank() ? padrao : origem;
    }

    static String formatar(BigDecimal valor) {
        return valor.stripTrailingZeros().toPlainString();
    }
}
