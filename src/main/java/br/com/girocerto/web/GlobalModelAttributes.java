package br.com.girocerto.web;

import br.com.girocerto.service.AlertaService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Disponibiliza o contador de alertas em todas as telas, para o cabecalho.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final AlertaService alertas;

    public GlobalModelAttributes(AlertaService alertas) {
        this.alertas = alertas;
    }

    @ModelAttribute("alertasAbertos")
    public long alertasAbertos() {
        try {
            // Sincroniza antes de contar para o cabecalho e o corpo da pagina
            // mostrarem o mesmo numero de pendencias.
            alertas.sincronizarValidades();
            return alertas.contarAbertos();
        } catch (RuntimeException e) {
            return 0;
        }
    }
}
