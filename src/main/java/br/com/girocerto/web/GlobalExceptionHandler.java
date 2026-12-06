package br.com.girocerto.web;

import br.com.girocerto.service.RegraNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Tratamento central de erros.
 *
 * Antes, uma regra de negocio violada em um GET (produto inexistente, por
 * exemplo) subia como 500 e mostrava a pagina padrao do servidor. Agora toda
 * excecao de negocio vira 400 com mensagem util, e erro inesperado vira 500
 * com texto generico, sem pilha, sem SQL e sem caminho de arquivo.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({RegraNegocioException.class, IllegalArgumentException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String regraDeNegocio(RuntimeException e, Model model, HttpServletRequest request) {
        log.info("Regra de negocio violada em {}: {}", request.getRequestURI(), e.getMessage());
        model.addAttribute("status", 400);
        model.addAttribute("mensagem", e.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String inesperado(Exception e, Model model, HttpServletRequest request) {
        log.error("Erro inesperado em {}", request.getRequestURI(), e);
        model.addAttribute("status", 500);
        model.addAttribute("mensagem",
                "Não foi possível concluir a operação. Tente novamente em instantes.");
        return "error";
    }
}
