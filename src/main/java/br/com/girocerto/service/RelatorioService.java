package br.com.girocerto.service;

import br.com.girocerto.repository.MovimentoRepository;
import br.com.girocerto.repository.MovimentoRepository.GiroItem;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RelatorioService {

    private final MovimentoRepository movimentos;

    public RelatorioService(MovimentoRepository movimentos) {
        this.movimentos = movimentos;
    }

    public Relatorio gerar(LocalDate inicio, LocalDate fim) {
        List<GiroItem> itens = movimentos.giroPorPeriodo(inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());
        BigDecimal total = itens.stream()
                .map(GiroItem::movimentado)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Linha> linhas = new ArrayList<>();
        BigDecimal acumulado = BigDecimal.ZERO;
        for (GiroItem item : itens) {
            BigDecimal valor = item.movimentado() == null ? BigDecimal.ZERO : item.movimentado();
            BigDecimal acumuladoAnterior = total.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO
                    : acumulado.multiply(BigDecimal.valueOf(100)).divide(total, 1, RoundingMode.HALF_UP);
            acumulado = acumulado.add(valor);
            BigDecimal percentual = total.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO
                    : acumulado.multiply(BigDecimal.valueOf(100)).divide(total, 1, RoundingMode.HALF_UP);
            // A classe olha o acumulado ANTES do item: assim o primeiro item que
            // sozinho passa de 80% continua sendo A, e nao escorrega para B.
            String classe = acumuladoAnterior.compareTo(BigDecimal.valueOf(80)) < 0 ? "A"
                    : acumuladoAnterior.compareTo(BigDecimal.valueOf(95)) < 0 ? "B" : "C";
            linhas.add(new Linha(item.nome(), item.unidade(), item.quantidade(), valor, percentual, classe));
        }
        return new Relatorio(inicio, fim, total, linhas);
    }

    public record Linha(String nome, String unidade, BigDecimal quantidade,
                        BigDecimal movimentado, BigDecimal acumuladoPercentual, String classe) {
    }

    public record Relatorio(LocalDate inicio, LocalDate fim, BigDecimal total, List<Linha> linhas) {
        public boolean vazio() {
            return linhas.isEmpty();
        }
    }
}
