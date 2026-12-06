package br.com.girocerto.repository;

import br.com.girocerto.domain.Produto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class ProdutoRepository {

    private final JdbcTemplate jdbc;

    public ProdutoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Produto> MAPPER = (rs, i) -> new Produto(
            rs.getLong("id"),
            rs.getString("codigo_barras"),
            rs.getString("nome"),
            rs.getString("categoria"),
            rs.getString("unidade"),
            rs.getBigDecimal("custo"),
            rs.getBigDecimal("preco"),
            rs.getBigDecimal("saldo"),
            rs.getBigDecimal("estoque_minimo"),
            rs.getString("validade") == null ? null : LocalDate.parse(rs.getString("validade")),
            rs.getInt("ativo") == 1);

    public List<Produto> listarAtivos(String filtro) {
        String termo = filtro == null ? "" : filtro.trim().toLowerCase();
        return jdbc.query("""
                SELECT * FROM produto
                 WHERE ativo = 1
                   AND (? = '' OR lower(nome) LIKE ? OR codigo_barras LIKE ?)
                 ORDER BY nome
                """, MAPPER, termo, "%" + termo + "%", "%" + termo + "%");
    }

    public Optional<Produto> porId(long id) {
        List<Produto> r = jdbc.query("SELECT * FROM produto WHERE id = ?", MAPPER, id);
        return r.stream().findFirst();
    }

    public Optional<Produto> porCodigo(String codigo) {
        List<Produto> r = jdbc.query("SELECT * FROM produto WHERE codigo_barras = ?", MAPPER, codigo);
        return r.stream().findFirst();
    }

    public boolean codigoEmUso(String codigo, Long ignorarId) {
        Integer n = jdbc.queryForObject("""
                SELECT COUNT(*) FROM produto
                 WHERE codigo_barras = ? AND (? IS NULL OR id <> ?)
                """, Integer.class, codigo, ignorarId, ignorarId);
        return n != null && n > 0;
    }

    public long inserir(String codigo, String nome, String categoria, String unidade,
                        BigDecimal custo, BigDecimal preco, BigDecimal saldo,
                        BigDecimal estoqueMinimo, LocalDate validade) {
        KeyHolder key = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                    INSERT INTO produto (codigo_barras, nome, categoria, unidade, custo, preco,
                                         saldo, estoque_minimo, validade, ativo, criado_em)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1, datetime('now','localtime'))
                    """, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, codigo);
            ps.setString(2, nome);
            ps.setString(3, categoria);
            ps.setString(4, unidade);
            ps.setBigDecimal(5, custo);
            ps.setBigDecimal(6, preco);
            ps.setBigDecimal(7, saldo);
            ps.setBigDecimal(8, estoqueMinimo);
            ps.setString(9, validade == null ? null : validade.toString());
            return ps;
        }, key);
        Number id = key.getKey();
        return id == null ? 0 : id.longValue();
    }

    public void atualizar(long id, String nome, String categoria, String unidade,
                          BigDecimal custo, BigDecimal preco, BigDecimal estoqueMinimo,
                          LocalDate validade) {
        jdbc.update("""
                UPDATE produto
                   SET nome = ?, categoria = ?, unidade = ?, custo = ?, preco = ?,
                       estoque_minimo = ?, validade = ?
                 WHERE id = ?
                """, nome, categoria, unidade, custo, preco, estoqueMinimo,
                validade == null ? null : validade.toString(), id);
    }

    public void atualizarSaldo(long id, BigDecimal saldo) {
        jdbc.update("UPDATE produto SET saldo = ? WHERE id = ?", saldo, id);
    }

    public BigDecimal saldoAtual(long id) {
        BigDecimal v = jdbc.queryForObject("SELECT saldo FROM produto WHERE id = ?", BigDecimal.class, id);
        return v == null ? BigDecimal.ZERO : v;
    }

    public void inativar(long id) {
        jdbc.update("UPDATE produto SET ativo = 0 WHERE id = ?", id);
    }

    public List<Produto> comValidadeProxima(LocalDate limite) {
        return jdbc.query("""
                SELECT * FROM produto
                 WHERE ativo = 1 AND validade IS NOT NULL AND validade <= ?
                 ORDER BY validade
                """, MAPPER, limite.toString());
    }

    public long total() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM produto WHERE ativo = 1", Long.class);
        return n == null ? 0 : n;
    }
}
