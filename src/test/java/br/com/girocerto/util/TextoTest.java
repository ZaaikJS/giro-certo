package br.com.girocerto.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextoTest {

    @Test
    @DisplayName("Remove marcacao HTML digitada no nome do produto")
    void removeMarcacao() {
        assertThat(Texto.limpar("<script>alert('x')</script> Ra\u00e7\u00e3o"))
                .isEqualTo("alert('x') Ra\u00e7\u00e3o");
    }

    @Test
    @DisplayName("Remove caracteres de controle e normaliza espacos")
    void normalizaEspacos() {
        assertThat(Texto.limpar("  Ra\u00e7\u00e3o   Golden\t15 kg  "))
                .isEqualTo("Ra\u00e7\u00e3o Golden 15 kg");
    }

    @Test
    @DisplayName("Texto vazio vira null para nao gravar campo em branco")
    void vazioViraNulo() {
        assertThat(Texto.limpar("   ")).isNull();
        assertThat(Texto.limpar("<>")).isNull();
        assertThat(Texto.limpar(null)).isNull();
    }

    @Test
    @DisplayName("limparOu devolve o padrao quando o texto fica vazio")
    void limparOuUsaPadrao() {
        assertThat(Texto.limparOu("   ", "sem observa\u00e7\u00e3o")).isEqualTo("sem observa\u00e7\u00e3o");
        assertThat(Texto.limparOu("Ajuste do m\u00eas", "x")).isEqualTo("Ajuste do m\u00eas");
    }
}
