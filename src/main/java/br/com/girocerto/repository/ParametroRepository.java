package br.com.girocerto.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class ParametroRepository {

    private final JdbcTemplate jdbc;

    public ParametroRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<String> valor(String chave) {
        var lista = jdbc.queryForList("SELECT valor FROM parametro WHERE chave = ?", String.class, chave);
        return lista.stream().findFirst();
    }
}
