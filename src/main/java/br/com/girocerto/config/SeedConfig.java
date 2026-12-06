package br.com.girocerto.config;

import br.com.girocerto.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SeedConfig {

    private static final Logger log = LoggerFactory.getLogger(SeedConfig.class);

    /**
     * Cria o administrador inicial apenas quando a base esta vazia.
     * A senha vem de configuracao externa e deve ser trocada no primeiro acesso.
     */
    @Bean
    ApplicationRunner seedAdmin(UsuarioRepository usuarios, PasswordEncoder encoder,
                                @Value("${girocerto.senha-inicial:admin123}") String senhaInicial) {
        return (ApplicationArguments args) -> {
            if (usuarios.contar() == 0) {
                usuarios.inserir("Administrador", "admin", encoder.encode(senhaInicial), "ADMIN");
                log.warn("Usuario admin criado com senha inicial configurada. Troque a senha no primeiro acesso.");
            }
        };
    }
}
