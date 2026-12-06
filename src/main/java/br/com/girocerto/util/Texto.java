package br.com.girocerto.util;

/**
 * Normalizacao de texto livre digitado no balcao.
 *
 * O Thymeleaf ja escapa a saida com th:text, mas a limpeza na entrada reduz
 * markup desnecessario no banco e evita que um nome de produto carregue
 * fragmento de HTML para relatorios e exports futuros.
 */
public final class Texto {

    private Texto() {
    }

    public static String limpar(String valor) {
        if (valor == null) {
            return null;
        }
        String semMarcacao = valor.replaceAll("<[^>]*>", " ");
        String semControle = semMarcacao.replaceAll("\\p{Cntrl}", " ");
        String normalizado = semControle.replaceAll("\\s+", " ").trim();
        return normalizado.isEmpty() ? null : normalizado;
    }

    public static String limparOu(String valor, String padrao) {
        String limpo = limpar(valor);
        return limpo == null ? padrao : limpo;
    }
}
