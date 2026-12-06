package br.com.girocerto.service;

import br.com.girocerto.domain.TipoMovimento;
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

/**
 * Teste de integracao do relatorio: le movimentos reais gravados no SQLite
 * e verifica total, ordenacao e classificacao ABC.
 */
class RelatorioServiceIntegrationTest {

    private ProdutoRepository produtos;
    private MovimentoRepository movimentos;
    private RelatorioService relatorios;
    private long usuarioId;

    @BeforeEach
    void preparar() throws Exception {
        Path arquivo = Path.of(System.getProperty("java.io.tmpdir"),
                "girocerto-rel-" + UUID.randomUUID() + ".db");
        Files.deleteIfExists(arquivo);

        DriverManagerDataSource dataSource = new DriverManagerDataSource("jdbc:sqlite:" + arquivo);
        dataSource.setDriverClassName("org.sqlite.JDBC");
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        ScriptUtils.executeSqlScript(dataSource.getConnection(), new ClassPathResource("schema.sql"));

        produtos = new ProdutoRepository(jdbc);
        movimentos = new MovimentoRepository(jdbc);
        relatorios = new RelatorioService(movimentos);

        UsuarioRepository usuarios = new UsuarioRepository(jdbc);
        usuarios.inserir("Operadora", "tania", "hash", "ADMIN");
        usuarioId = usuarios.porNomeUsuario("tania").orElseThrow().id();
    }

    private long produto(String nome, String preco) {
        return produtos.inserir("789" + Math.abs(nome.hashCode()), nome, "RACAO", "UN",
                new BigDecimal("5.00"), new BigDecimal(preco), new BigDecimal("100"),
                new BigDecimal("5"), LocalDate.now().plusDays(120));
    }

    private void venda(long produtoId, String quantidade, String saldo) {
        movimentos.inserir(produtoId, TipoMovimento.SAIDA, new BigDecimal(quantidade),
                new BigDecimal(saldo), "PDV", usuarioId, null);
    }

    @Test
    @DisplayName("Soma o valor vendido e ordena do maior para o menor")
    void totalEOrdenacao() {
        long racao = produto("Ração 15 kg", "129.90");
        long sache = produto("Sachê", "4.99");

        venda(racao, "10", "90");   // 1299,00
        venda(sache, "30", "70");   //  149,70

        var relatorio = relatorios.gerar(LocalDate.now().minusDays(1), LocalDate.now());

        assertThat(relatorio.total()).isEqualByComparingTo("1448.70");
        assertThat(relatorio.linhas()).hasSize(2);
        assertThat(relatorio.linhas().get(0).nome()).isEqualTo("Ração 15 kg");
        assertThat(relatorio.linhas().get(1).nome()).isEqualTo("Sachê");
    }

    @Test
    @DisplayName("Classifica em ABC pelo acumulado do valor movimentado")
    void classificacaoAbc() {
        long a = produto("Item A", "100.00");
        long b = produto("Item B", "10.00");
        long c = produto("Item C", "1.00");

        venda(a, "90", "10");  // 9000 -> 91,8% do total
        venda(b, "70", "10");  //  700 -> 98,9%
        venda(c, "100", "10"); //  100 -> 100%

        var linhas = relatorios.gerar(LocalDate.now().minusDays(1), LocalDate.now()).linhas();

        assertThat(linhas).extracting(RelatorioService.Linha::classe)
                .containsExactly("A", "B", "C");
        assertThat(linhas.get(2).acumuladoPercentual()).isEqualByComparingTo("100.0");
    }

    @Test
    @DisplayName("Período sem venda devolve relatório vazio com total zero")
    void periodoSemMovimento() {
        produto("Produto parado", "50.00");

        var relatorio = relatorios.gerar(LocalDate.now().minusDays(30), LocalDate.now().minusDays(20));

        assertThat(relatorio.vazio()).isTrue();
        assertThat(relatorio.total()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("Entrada não entra no relatório de giro de vendas")
    void entradaNaoContaComoVenda() {
        long item = produto("Reposição", "20.00");
        movimentos.inserir(item, TipoMovimento.ENTRADA, new BigDecimal("50"),
                new BigDecimal("50"), "COMPRA", usuarioId, null);

        var relatorio = relatorios.gerar(LocalDate.now().minusDays(1), LocalDate.now());

        assertThat(relatorio.vazio()).isTrue();
    }
}
