package br.com.girocerto.web;

import br.com.girocerto.repository.MovimentoRepository;
import br.com.girocerto.repository.ProdutoRepository;
import br.com.girocerto.service.AlertaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final AlertaService alertas;
    private final ProdutoRepository produtos;
    private final MovimentoRepository movimentos;

    public HomeController(AlertaService alertas, ProdutoRepository produtos, MovimentoRepository movimentos) {
        this.alertas = alertas;
        this.produtos = produtos;
        this.movimentos = movimentos;
    }

    @GetMapping("/")
    public String inicio(Authentication autenticacao, Model model) {
        alertas.sincronizarValidades();
        model.addAttribute("alertas", alertas.contarAbertos());
        model.addAttribute("produtos", produtos.total());
        model.addAttribute("movimentos", movimentos.totalMovimentos());
        model.addAttribute("operadora", autenticacao.getName());
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
