package br.com.girocerto;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
public class GiroCertoApplication {

    public static void main(String[] args) throws IOException {
        garantirPastaDoBanco();
        SpringApplication.run(GiroCertoApplication.class, args);
    }

    /**
     * O SQLite nao cria diretorio. Antes de subir o contexto, garantimos a pasta
     * de dados para que a primeira execucao funcione em qualquer maquina.
     */
    private static void garantirPastaDoBanco() throws IOException {
        String caminho = System.getenv().getOrDefault("GIROCERTO_DB", "./dados/girocerto.db");
        Path arquivo = Path.of(caminho).toAbsolutePath();
        Path pasta = arquivo.getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);
        }
    }
}
