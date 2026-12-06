package br.com.girocerto.service;

import br.com.girocerto.domain.Produto;
import br.com.girocerto.domain.TipoMovimento;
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

class MovimentacaoServiceTest {

    private ProdutoRepository produtos;
    private MovimentacaoService movimentacoes;
    private long usuarioId;
    private long produtoId;

    @BeforeEach
    void preparar() throws Exception {
        Path arquivo = Path.of(System.getProperty("java.io.tmpdir"),
                "girocerto-mov-" + UUID.randomUUID() + ".db");
        Files.deleteIfExists(arquivo);

        DriverManagerDataSource dataSource = new DriverManagerDataSource("jdbc:sqlite:" + arquivo);
        dataSource.setDriverClassName("org.sqlite.JDBC");
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        ScriptUtils.executeSqlScript(dataSource.getConnection(), new ClassPathResource("schema.sql"));

        produtos = new ProdutoRepository(jdbc);
        AlertaService alertas = new AlertaService(new AlertaRepository(jdbc), produtos, 30);
        movimentacoes = new MovimentacaoService(new EstoqueService(produtos, new MovimentoRepository(jdbc), alertas));

        UsuarioRepository usuarios = new UsuarioRepository(jdbc);
        usuarios.inserir("Operadora", "tania", "hash", "ADMIN");
        usuarioId = usuarios.porNomeUsuario("tania").orElseThrow().id();

        produtoId = produtos.inserir("78912345", "Ração de teste", "RACAO", "UN",
                new BigDecimal("10.00"), new BigDecimal("15.00"), new BigDecimal("5"),
                new BigDecimal("2"), LocalDate.now().plusDays(60));
    }

    @Test
    @DisplayName("Registra saida e devolve mensagem pronta para a tela")
    void saidaComMensagem() {
        var r = movimentacoes.registrar("SAIDA", produtoId, BigDecimal.ONE, null, null, usuarioId);

        assertThat(r.saldo()).isEqualByComparingTo("4");
        assertThat(r.mensagem()).isEqualTo("Saída registrada. Novo saldo: 4");
    }

    @Test
    @DisplayName("Tipo em minúsculas é aceito e normalizado")
    void tipoNormalizado() {
        var r = movimentacoes.registrar("entrada", produtoId, new BigDecimal("2"), null, null, usuarioId);

        assertThat(r.saldo()).isEqualByComparingTo("7");
        assertThat(r.mensagem()).startsWith("Entrada registrada");
    }

    @Test
    @DisplayName("Tipo desconhecido é rejeitado antes de tocar no banco")
    void tipoInvalido() {
        assertThatThrownBy(() -> movimentacoes.registrar("TRANSFERENCIA", produtoId, BigDecimal.ONE, null, null, usuarioId))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(produtos.saldoAtual(produtoId)).isEqualByComparingTo("5");
    }

    @Test
    @DisplayName("Ajuste limpa marcação da justificativa antes de gravar")
    void ajusteLimpaObservacao() {
        var r = movimentacoes.registrar("AJUSTE", produtoId, null, new BigDecimal("3"),
                "<b>contagem</b> do mês", usuarioId);

        assertThat(r.saldo()).isEqualByComparingTo("3");
        Produto produto = produtos.porId(produtoId).orElseThrow();
        assertThat(produto.saldo()).isEqualByComparingTo("3");
    }

    @Test
    @DisplayName("Tipo nulo cai no padrão de saída")
    void tipoNuloViraSaida() {
        assertThat(TipoMovimento.de(null)).isEqualTo(TipoMovimento.SAIDA);
    }
}
