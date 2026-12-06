package br.com.girocerto.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de integracao: repository real contra SQLite real, sem mock.
 */
class ProdutoRepositoryIntegrationTest {

    private ProdutoRepository produtos;
    private JdbcTemplate jdbc;

    @BeforeEach
    void preparar() throws Exception {
        Path arquivo = Path.of(System.getProperty("java.io.tmpdir"),
                "girocerto-repo-" + UUID.randomUUID() + ".db");
        Files.deleteIfExists(arquivo);

        DriverManagerDataSource dataSource = new DriverManagerDataSource("jdbc:sqlite:" + arquivo);
        dataSource.setDriverClassName("org.sqlite.JDBC");
        jdbc = new JdbcTemplate(dataSource);
        ScriptUtils.executeSqlScript(dataSource.getConnection(), new ClassPathResource("schema.sql"));
        produtos = new ProdutoRepository(jdbc);
    }

    private long salvar(String codigo, String nome, String unidade, String saldo, LocalDate validade) {
        return produtos.inserir(codigo, nome, "RACAO", unidade,
                new BigDecimal("10.00"), new BigDecimal("15.00"),
                new BigDecimal(saldo), new BigDecimal("2"), validade);
    }

    @Test
    @DisplayName("Grava, busca por código e confirma o saldo inicial")
    void inserirEBuscarPorCodigo() {
        long id = salvar("7891234567890", "Ração Adulto 1 kg", "UN", "3", null);

        var produto = produtos.porCodigo("7891234567890").orElseThrow();

        assertThat(produto.id()).isEqualTo(id);
        assertThat(produto.nome()).isEqualTo("Ração Adulto 1 kg");
        assertThat(produto.saldo()).isEqualByComparingTo("3");
        assertThat(produto.permiteFracao()).isFalse();
    }

    @Test
    @DisplayName("Código de barras duplicado é detectado antes de gravar")
    void codigoEmUso() {
        salvar("7890000000001", "Produto A", "UN", "1", null);

        assertThat(produtos.codigoEmUso("7890000000001", null)).isTrue();
        assertThat(produtos.codigoEmUso("7890000000001", 1L)).isFalse();
        assertThat(produtos.codigoEmUso("7890000000002", null)).isFalse();
    }

    @Test
    @DisplayName("Busca textual encontra por nome e por código, ignorando inativos")
    void listarComFiltro() {
        long id = salvar("7891111111111", "Ração Golden 15 kg", "UN", "5", null);
        salvar("7892222222222", "Sachê de carne", "UN", "20", null);

        assertThat(produtos.listarAtivos("golden")).hasSize(1);
        assertThat(produtos.listarAtivos("7892222")).hasSize(1);
        assertThat(produtos.listarAtivos("")).hasSize(2);

        produtos.inativar(id);
        assertThat(produtos.listarAtivos("")).hasSize(1);
        assertThat(produtos.total()).isEqualTo(1);
    }

    @Test
    @DisplayName("Atualiza cadastro e saldo sem tocar no código de barras")
    void atualizarEAlterarSaldo() {
        long id = salvar("7893333333333", "Nome antigo", "UN", "4", null);

        produtos.atualizar(id, "Nome novo", "PETISCO", "KG", new BigDecimal("11.50"),
                new BigDecimal("19.90"), new BigDecimal("6"), LocalDate.parse("2027-05-10"));
        produtos.atualizarSaldo(id, new BigDecimal("12.500"));

        var produto = produtos.porId(id).orElseThrow();
        assertThat(produto.nome()).isEqualTo("Nome novo");
        assertThat(produto.categoria()).isEqualTo("PETISCO");
        assertThat(produto.unidade()).isEqualTo("KG");
        assertThat(produto.permiteFracao()).isTrue();
        assertThat(produto.preco()).isEqualByComparingTo("19.90");
        assertThat(produto.saldo()).isEqualByComparingTo("12.5");
        assertThat(produto.validade()).isEqualTo(LocalDate.parse("2027-05-10"));
        assertThat(produto.codigoBarras()).isEqualTo("7893333333333");
    }

    @Test
    @DisplayName("Lista apenas produtos com validade dentro do limite informado")
    void validadeProxima() {
        salvar("7894444444444", "Vence logo", "UN", "5", LocalDate.now().plusDays(10));
        salvar("7895555555555", "Vence depois", "UN", "5", LocalDate.now().plusDays(90));
        salvar("7896666666666", "Sem validade", "UN", "5", null);

        var proximos = produtos.comValidadeProxima(LocalDate.now().plusDays(30));

        assertThat(proximos).hasSize(1);
        assertThat(proximos.get(0).nome()).isEqualTo("Vence logo");
    }
}
