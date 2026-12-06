package br.com.girocerto.web;

import br.com.girocerto.service.AlertaService;
import br.com.girocerto.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/alertas")
public class AlertaController {

    private final AlertaService alertas;
    private final UsuarioService usuarios;

    public AlertaController(AlertaService alertas, UsuarioService usuarios) {
        this.alertas = alertas;
        this.usuarios = usuarios;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String tipo, Model model) {
        var lista = alertas.listar(tipo);
        model.addAttribute("alertas", lista);
        model.addAttribute("filtro", tipo == null ? "" : tipo);
        model.addAttribute("totalRuptura", lista.stream().filter(a -> a.isRuptura()).count());
        model.addAttribute("totalValidade", lista.stream().filter(a -> a.isVencimento()).count());
        model.addAttribute("totalRisco", lista.stream().filter(a -> a.isRisco()).count());
        return "alertas";
    }

    @PostMapping("/resolver/{id}")
    public String resolver(@PathVariable long id, Authentication autenticacao, RedirectAttributes redirect) {
        alertas.resolver(id, usuarios.idDoUsuario(autenticacao.getName()));
        redirect.addFlashAttribute("sucesso", "Alerta marcado como resolvido.");
        return "redirect:/alertas";
    }
}
