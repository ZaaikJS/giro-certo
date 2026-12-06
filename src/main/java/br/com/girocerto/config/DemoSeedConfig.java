package br.com.girocerto.config;

import br.com.girocerto.repository.ProdutoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Carga opcional de dados ficticios para demonstracao e teste de interface.
 * Ativar com girocerto.demo=true. Nao roda quando ja existe produto cadastrado.
 */
@Configuration
public class DemoSeedConfig {

    private static final Logger log = LoggerFactory.getLogger(DemoSeedConfig.class);

    @Bean
    ApplicationRunner seedDemo(ProdutoRepository produtos,
                               @Value("${girocerto.demo:false}") boolean demo) {
        return args -> {
            if (!demo || produtos.total() > 0) {
                return;
            }
            LocalDate hoje = LocalDate.now();
            produtos.inserir("7891234567890", "Ração Pedigree Adulto 1 kg", "RACAO", "UN",
                    new BigDecimal("12.50"), new BigDecimal("18.90"), new BigDecimal("3"),
                    new BigDecimal("5"), LocalDate.parse("2027-03-12"));
            produtos.inserir("7899876543210", "Ração Golden Adulto 15 kg", "RACAO", "UN",
                    new BigDecimal("89.90"), new BigDecimal("129.90"), BigDecimal.ZERO,
                    new BigDecimal("5"), LocalDate.parse("2027-06-30"));
            produtos.inserir("7891112223334", "Sachê Whiskas Carne 85 g", "PETISCO", "UN",
                    new BigDecimal("3.10"), new BigDecimal("4.99"), new BigDecimal("24"),
                    new BigDecimal("12"), hoje.plusDays(12));
            produtos.inserir("7895556667778", "Ração Granel Frango", "RACAO", "KG",
                    new BigDecimal("7.20"), new BigDecimal("12.90"), new BigDecimal("18.5"),
                    new BigDecimal("10"), LocalDate.parse("2027-01-20"));
            produtos.inserir("7894445556667", "Vermífugo Canino 10 kg", "MEDICAMENTO", "UN",
                    new BigDecimal("38.00"), new BigDecimal("59.90"), new BigDecimal("6"),
                    new BigDecimal("3"), LocalDate.parse("2026-12-28"));
            produtos.inserir("7897778889990", "Shampoo Neutro 500 ml", "HIGIENE", "UN",
                    new BigDecimal("11.00"), new BigDecimal("19.90"), new BigDecimal("9"),
                    new BigDecimal("4"), null);
            produtos.inserir("7890001112223", "Bacia Plástica Pequena", "UTILIDADE", "UN",
                    new BigDecimal("6.50"), new BigDecimal("12.00"), new BigDecimal("2"),
                    new BigDecimal("3"), null);
            log.info("Dados de demonstracao carregados.");
        };
    }
}
