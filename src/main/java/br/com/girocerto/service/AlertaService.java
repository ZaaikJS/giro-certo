package br.com.girocerto.service;

import br.com.girocerto.domain.Alerta;
import br.com.girocerto.domain.Produto;
import br.com.girocerto.domain.TipoAlerta;
import br.com.girocerto.repository.AlertaRepository;
import br.com.girocerto.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class AlertaService {

    private final AlertaRepository alertas;
    private final ProdutoRepository produtos;
    private final int diasAlertaValidade;

    public AlertaService(AlertaRepository alertas, ProdutoRepository produtos,
                         @Value("${girocerto.dias-alerta-validade:30}") int diasAlertaValidade) {
        this.alertas = alertas;
        this.produtos = produtos;
        this.diasAlertaValidade = diasAlertaValidade;
    }

    public int diasAlertaValidade() {
        return diasAlertaValidade;
    }

    /** Gera alerta de ruptura ou de risco conforme o saldo apos a movimentacao. */
    public void sincronizarPorSaldo(Produto produto, BigDecimal saldo) {
        if (saldo.compareTo(BigDecimal.ZERO) <= 0) {
            alertas.abrir(produto.id(), TipoAlerta.RUPTURA);
            alertas.resolverPorProduto(produto.id(), TipoAlerta.RISCO);
            return;
        }
        if (produto.estoqueMinimo() != null && saldo.compareTo(produto.estoqueMinimo()) <= 0) {
            alertas.abrir(produto.id(), TipoAlerta.RISCO);
        } else {
            alertas.resolverPorProduto(produto.id(), TipoAlerta.RISCO);
        }
        alertas.resolverPorProduto(produto.id(), TipoAlerta.RUPTURA);
    }

    /** Resolve alertas de estoque quando a entrada devolve o saldo para a faixa segura. */
    public void resolverPorSaldo(long produtoId, BigDecimal saldo, BigDecimal minimo) {
        if (saldo.compareTo(BigDecimal.ZERO) > 0) {
            alertas.resolverPorProduto(produtoId, TipoAlerta.RUPTURA);
        }
        if (minimo != null && saldo.compareTo(minimo) > 0) {
            alertas.resolverPorProduto(produtoId, TipoAlerta.RISCO);
        }
    }

    /** Percorre os produtos com validade proxima e garante o alerta correspondente. */
    public int sincronizarValidades() {
        int avaliados = 0;
        LocalDate limite = LocalDate.now().plusDays(diasAlertaValidade);
        for (Produto produto : produtos.comValidadeProxima(limite)) {
            alertas.abrir(produto.id(), TipoAlerta.VALIDADE);
            avaliados++;
        }
        return avaliados;
    }

    public List<Alerta> listar(String tipo) {
        sincronizarValidades();
        return alertas.abertos(TipoAlerta.de(tipo));
    }

    public long contarAbertos() {
        return alertas.contarAbertos();
    }

    public void resolver(long alertaId, long usuarioId) {
        alertas.resolver(alertaId, usuarioId);
    }
}
