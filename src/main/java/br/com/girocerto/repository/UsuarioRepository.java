package br.com.girocerto.repository;

import br.com.girocerto.domain.Usuario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbc;

    public UsuarioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Usuario> MAPPER = (rs, i) -> new Usuario(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getString("nome_usuario"),
            rs.getString("senha_hash"),
            rs.getString("perfil"),
            rs.getInt("ativo") == 1);

    public Optional<Usuario> porNomeUsuario(String nomeUsuario) {
        List<Usuario> r = jdbc.query("SELECT * FROM usuario WHERE nome_usuario = ?", MAPPER, nomeUsuario);
        return r.stream().findFirst();
    }

    public Optional<Usuario> porId(long id) {
        List<Usuario> r = jdbc.query("SELECT * FROM usuario WHERE id = ?", MAPPER, id);
        return r.stream().findFirst();
    }

    public long contar() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM usuario", Long.class);
        return n == null ? 0 : n;
    }

    public void inserir(String nome, String nomeUsuario, String senhaHash, String perfil) {
        jdbc.update("""
                INSERT INTO usuario (nome, nome_usuario, senha_hash, perfil, ativo, criado_em)
                VALUES (?, ?, ?, ?, 1, datetime('now','localtime'))
                """, nome, nomeUsuario, senhaHash, perfil);
    }

    public void atualizarSenha(long id, String senhaHash) {
        jdbc.update("UPDATE usuario SET senha_hash = ? WHERE id = ?", senhaHash, id);
    }
}
