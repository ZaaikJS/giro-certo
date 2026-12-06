package br.com.girocerto.repository;

import br.com.girocerto.domain.Movimento;
import br.com.girocerto.domain.TipoMovimento;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Repository
public class MovimentoRepository {

    public static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JdbcTemplate jdbc;

    public MovimentoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Movimento> MAPPER = (rs, i) -> new Movimento(
            rs.getLong("id"),
            rs.getLong("produto_id"),
            TipoMovimento.valueOf(rs.getString("tipo")),
            rs.getBigDecimal("quantidade"),
            rs.getBigDecimal("saldo_apos"),
            rs.getString("origem"),
            rs.getLong("usuario_id"),
            rs.getString("observacao"),
            LocalDateTime.parse(rs.getString("criado_em").replace(' ', 'T')));

    public void inserir(long produtoId, TipoMovimento tipo, BigDecimal quantidade, BigDecimal saldoApos,
                        String origem, long usuarioId, String observacao) {
        jdbc.update("""
                INSERT INTO movimento (produto_id, tipo, quantidade, saldo_apos, origem,
                                       usuario_id, observacao, criado_em)
                VALUES (?, ?, ?, ?, ?, ?, ?, datetime('now','localtime'))
                """, produtoId, tipo.name(), quantidade, saldoApos, origem, usuarioId, observacao);
    }

    public List<Movimento> ultimosDoProduto(long produtoId, int limite) {
        return jdbc.query("""
                SELECT * FROM movimento WHERE produto_id = ?
                 ORDER BY id DESC LIMIT ?
                """, MAPPER, produtoId, limite);
    }

    public List<GiroItem> giroPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return jdbc.query("""
                SELECT p.id, p.nome, p.unidade,
                       SUM(m.quantidade)                       AS quantidade,
                       SUM(m.quantidade * p.preco)             AS movimentado
                  FROM movimento m
                  JOIN produto p ON p.id = m.produto_id
                 WHERE m.tipo = 'SAIDA' AND m.criado_em >= ? AND m.criado_em < ?
                 GROUP BY p.id, p.nome, p.unidade
                 ORDER BY movimentado DESC
                """, (rs, i) -> new GiroItem(
                        rs.getLong("id"),
                        rs.getString("nome"),
                        rs.getString("unidade"),
                        rs.getBigDecimal("quantidade"),
                        rs.getBigDecimal("movimentado")), TS.format(inicio), TS.format(fim));
    }

    public long totalMovimentos() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM movimento", Long.class);
        return n == null ? 0 : n;
    }

    public Optional<Movimento> ultimoDoProduto(long produtoId) {
        return ultimosDoProduto(produtoId, 1).stream().findFirst();
    }

    public record GiroItem(long produtoId, String nome, String unidade,
                           BigDecimal quantidade, BigDecimal movimentado) {
    }
}
