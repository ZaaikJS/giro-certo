package br.com.girocerto.service;

import br.com.girocerto.domain.TipoMovimento;
import br.com.girocerto.util.Texto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Orquestra o formulario de movimentacao e devolve a mensagem que a tela exibe.
 * O controller deixou de conhecer regra de negocio e passou a apenas traduzir
 * entrada HTTP em chamada de servico.
 */
@Service
public class MovimentacaoService {

    private final EstoqueService estoque;

    public MovimentacaoService(EstoqueService estoque) {
        this.estoque = estoque;
    }

    public Resultado registrar(String tipoInformado, long produtoId, BigDecimal quantidade,
                               BigDecimal saldoContado, String observacao, long usuarioId) {

        TipoMovimento tipo = TipoMovimento.de(tipoInformado);

        return switch (tipo) {
            case ENTRADA -> resultado(
                    estoque.registrarEntrada(produtoId, quantidade, usuarioId, "COMPRA"),
                    "Entrada registrada. Novo saldo: ");
            case AJUSTE -> resultado(
                    estoque.registrarAjuste(produtoId, saldoContado, usuarioId,
                            Texto.limparOu(observacao, "")),
                    "Inventário ajustado. Novo saldo: ");
            case SAIDA -> resultado(
                    estoque.registrarSaida(produtoId, quantidade, usuarioId, "PDV"),
                    "Saída registrada. Novo saldo: ");
        };
    }

    private Resultado resultado(BigDecimal saldo, String prefixo) {
        return new Resultado(saldo, prefixo + saldo.stripTrailingZeros().toPlainString());
    }

    public record Resultado(BigDecimal saldo, String mensagem) {
    }
}
