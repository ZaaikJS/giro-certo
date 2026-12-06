package br.com.girocerto.repository;

import br.com.girocerto.domain.Alerta;
import br.com.girocerto.domain.TipoAlerta;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class AlertaRepository {

    private final JdbcTemplate jdbc;

    public AlertaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Alerta> MAPPER = (rs, i) -> new Alerta(
            rs.getLong("id"),
            rs.getLong("produto_id"),
            rs.getString("produto_nome"),
            TipoAlerta.valueOf(rs.getString("tipo")),
            rs.getString("status"),
            rs.getBigDecimal("saldo"),
            rs.getBigDecimal("estoque_minimo"),
            rs.getString("validade") == null ? null : LocalDate.parse(rs.getString("validade")),
            LocalDateTime.parse(rs.getString("gerado_em").replace(' ', 'T')),
            rs.getString("resolvido_em") == null ? null
                    : LocalDateTime.parse(rs.getString("resolvido_em").replace(' ', 'T')));

    private static final String SELECT = """
            SELECT a.id, a.produto_id, p.nome AS produto_nome, a.tipo, a.status,
                   p.saldo, p.estoque_minimo, p.validade, a.gerado_em, a.resolvido_em
              FROM alerta a
              JOIN produto p ON p.id = a.produto_id
            """;

    public List<Alerta> abertos(TipoAlerta tipo) {
        String filtro = tipo == null ? "" : tipo.name();
        return jdbc.query(SELECT + """
                 WHERE a.status = 'ABERTO' AND (? = '' OR a.tipo = ?)
                 ORDER BY CASE a.tipo WHEN 'RUPTURA' THEN 0 WHEN 'VALIDADE' THEN 1 ELSE 2 END,
                          coalesce(p.validade, '9999-12-31'), p.nome
                """, MAPPER, filtro, filtro);
    }

    public List<Alerta> abertosDoProduto(long produtoId) {
        return jdbc.query(SELECT + " WHERE a.status = 'ABERTO' AND a.produto_id = ?", MAPPER, produtoId);
    }

    /** Insere o alerta se ainda nao existir um aberto do mesmo tipo para o produto. */
    public void abrir(long produtoId, TipoAlerta tipo) {
        jdbc.update("""
                INSERT INTO alerta (produto_id, tipo, status, gerado_em)
                SELECT ?, ?, 'ABERTO', datetime('now','localtime')
                 WHERE NOT EXISTS (
                       SELECT 1 FROM alerta
                        WHERE produto_id = ? AND tipo = ? AND status = 'ABERTO')
                """, produtoId, tipo.name(), produtoId, tipo.name());
    }

    public int resolver(long alertaId, long usuarioId) {
        return jdbc.update("""
                UPDATE alerta
                   SET status = 'RESOLVIDO',
                       resolvido_em = datetime('now','localtime'),
                       resolvido_por = ?
                 WHERE id = ? AND status = 'ABERTO'
                """, usuarioId, alertaId);
    }

    public int resolverPorProduto(long produtoId, TipoAlerta tipo) {
        return jdbc.update("""
                UPDATE alerta
                   SET status = 'RESOLVIDO', resolvido_em = datetime('now','localtime')
                 WHERE produto_id = ? AND tipo = ? AND status = 'ABERTO'
                """, produtoId, tipo.name());
    }

    public long contarAbertos() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM alerta WHERE status = 'ABERTO'", Long.class);
        return n == null ? 0 : n;
    }
}
