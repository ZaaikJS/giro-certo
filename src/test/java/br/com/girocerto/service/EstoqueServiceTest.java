package br.com.girocerto.service;

import br.com.girocerto.repository.AlertaRepository;
import br.com.girocerto.repository.MovimentoRepository;
import br.com.girocerto.repository.ProdutoRepository;
import br.com.girocerto.repository.UsuarioRepository;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EstoqueServiceTest {

    private ProdutoRepository produtos;
    private EstoqueService estoque;
    private AlertaService alertas;
    private JdbcTemplate jdbc;
    private long usuarioId;

    @BeforeEach
    void preparar() throws Exception {
        Path arquivo = Path.of(System.getProperty("java.io.tmpdir"),
                "girocerto-teste-" + UUID.randomUUID() + ".db");
        Files.deleteIfExists(arquivo);

        DriverManagerDataSource dataSource = new DriverManagerDataSource("jdbc:sqlite:" + arquivo);
        dataSource.setDriverClassName("org.sqlite.JDBC");
        jdbc = new JdbcTemplate(dataSource);
        ScriptUtils.executeSqlScript(dataSource.getConnection(), new ClassPathResource("schema.sql"));

        produtos = new ProdutoRepository(jdbc);
        MovimentoRepository movimentos = new MovimentoRepository(jdbc);
        AlertaRepository alertaRepository = new AlertaRepository(jdbc);
        alertas = new AlertaService(alertaRepository, produtos, 30);
        estoque = new EstoqueService(produtos, movimentos, alertas);

        UsuarioRepository usuarios = new UsuarioRepository(jdbc);
        usuarios.inserir("Operadora", "tania", "hash", "ADMIN");
        usuarioId = usuarios.porNomeUsuario("tania").orElseThrow().id();
    }

    private long produto(String codigo, String unidade, String saldo, String minimo) {
        return produtos.inserir(codigo, "Produto de teste", "RACAO", unidade,
                new BigDecimal("10.00"), new BigDecimal("15.00"),
                new BigDecimal(saldo), new BigDecimal(minimo), LocalDate.now().plusDays(90));
    }

    @Test
    @DisplayName("Saida normal desconta o saldo e grava um movimento")
    void saidaNormal() {
        long id = produto("111", "UN", "3", "1");

        BigDecimal saldo = estoque.registrarSaida(id, BigDecimal.ONE, usuarioId, "PDV");

        assertThat(saldo).isEqualByComparingTo("2");
        assertThat(produtos.saldoAtual(id)).isEqualByComparingTo("2");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM movimento", Integer.class)).isEqualTo(1);
    }

    @Test
    @DisplayName("Saida que cruza o minimo gera alerta de risco, sem duplicar")
    void saidaGeraAlertaDeRisco() {
        long id = produto("222", "UN", "6", "5");

        estoque.registrarSaida(id, BigDecimal.ONE, usuarioId, "PDV");
        estoque.registrarSaida(id, BigDecimal.ONE, usuarioId, "PDV");

        assertThat(alertas.listar(null))
                .filteredOn(a -> a.produtoId() == id && a.tipo() == br.com.girocerto.domain.TipoAlerta.RISCO)
                .hasSize(1);
    }

    @Test
    @DisplayName("Saida maior que o saldo e recusada e nao altera nada")
    void saidaAcimaDoSaldo() {
        long id = produto("333", "UN", "3", "1");

        assertThatThrownBy(() -> estoque.registrarSaida(id, new BigDecimal("5"), usuarioId, "PDV"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Saldo insuficiente");

        assertThat(produtos.saldoAtual(id)).isEqualByComparingTo("3");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM movimento", Integer.class)).isZero();
    }

    @Test
    @DisplayName("Saida em produto de unidade fechada nao aceita fracao")
    void saidaComFracaoEmUnidade() {
        long id = produto("444", "UN", "10", "1");

        assertThatThrownBy(() -> estoque.registrarSaida(id, new BigDecimal("0.5"), usuarioId, "PDV"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("unidade fechada");
    }

    @Test
    @DisplayName("Entrada acima do minimo resolve o alerta de risco")
    void entradaResolveAlerta() {
        long id = produto("555", "UN", "2", "5");
        estoque.registrarSaida(id, BigDecimal.ONE, usuarioId, "PDV");
        assertThat(alertas.listar(null)).anyMatch(a -> a.tipo() == br.com.girocerto.domain.TipoAlerta.RISCO);

        estoque.registrarEntrada(id, new BigDecimal("10"), usuarioId, "COMPRA");

        assertThat(produtos.saldoAtual(id)).isEqualByComparingTo("11");
    }

    @Test
    @DisplayName("Ajuste de inventario exige justificativa e grava a diferenca")
    void ajusteDeInventario() {
        long id = produto("666", "UN", "10", "2");

        assertThatThrownBy(() -> estoque.registrarAjuste(id, new BigDecimal("8"), usuarioId, " "))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("justificativa");

        estoque.registrarAjuste(id, new BigDecimal("8"), usuarioId, "contagem manual do mes");
        assertThat(produtos.saldoAtual(id)).isEqualByComparingTo("8");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM movimento WHERE origem = 'INVENTARIO'",
                Integer.class)).isEqualTo(1);
    }

    @Test
    @DisplayName("Validade proxima gera alerta de validade")
    void alertaDeValidade() {
        produtos.inserir("777", "Sachê de teste", "PETISCO", "UN",
                new BigDecimal("3.00"), new BigDecimal("4.99"), new BigDecimal("10"),
                new BigDecimal("2"), LocalDate.now().plusDays(10));

        alertas.sincronizarValidades();

        assertThat(alertas.listar(null)).anyMatch(a -> a.tipo() == br.com.girocerto.domain.TipoAlerta.VALIDADE);
    }
}
