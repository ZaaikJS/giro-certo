package br.com.girocerto.web;

import br.com.girocerto.service.RegraNegocioException;
import br.com.girocerto.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SenhaController {

    private final UsuarioService usuarios;

    public SenhaController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/senha")
    public String formulario() {
        return "senha";
    }

    @PostMapping("/senha")
    public String trocar(@RequestParam String senhaAtual,
                         @RequestParam String novaSenha,
                         @RequestParam String confirmacao,
                         Authentication autenticacao,
                         Model model,
                         RedirectAttributes redirect) {
        if (!novaSenha.equals(confirmacao)) {
            model.addAttribute("erro", "A confirmação não confere com a nova senha.");
            return "senha";
        }
        try {
            usuarios.trocarSenha(autenticacao.getName(), senhaAtual, novaSenha);
            redirect.addFlashAttribute("sucesso", "Senha alterada com sucesso.");
            return "redirect:/";
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return "senha";
        }
    }
}
