package br.com.girocerto.web;

import br.com.girocerto.domain.Produto;
import br.com.girocerto.repository.ProdutoRepository;
import br.com.girocerto.service.EstoqueService;
import br.com.girocerto.service.RegraNegocioException;
import br.com.girocerto.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Optional;

@Controller
@RequestMapping("/movimentacao")
public class MovimentacaoController {

    private final ProdutoRepository produtos;
    private final EstoqueService estoque;
    private final UsuarioService usuarios;

    public MovimentacaoController(ProdutoRepository produtos, EstoqueService estoque, UsuarioService usuarios) {
        this.produtos = produtos;
        this.estoque = estoque;
        this.usuarios = usuarios;
    }

    @GetMapping
    public String formulario(@RequestParam(required = false) String codigo, Model model) {
        if (!model.containsAttribute("form")) {
            MovimentacaoForm form = new MovimentacaoForm();
            form.setCodigoBarras(codigo);
            model.addAttribute("form", form);
            model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "form",
                    new BeanPropertyBindingResult(form, "form"));
        }
        if (codigo != null && !codigo.isBlank()) {
            produtos.porCodigo(codigo.trim()).ifPresent(p -> model.addAttribute("produto", p));
        }
        return "movimentacao";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("form") MovimentacaoForm form, BindingResult resultado,
                            Authentication autenticacao, Model model, RedirectAttributes redirect) {
        Optional<Produto> encontrado = form.getCodigoBarras() == null
                ? Optional.empty()
                : produtos.porCodigo(form.getCodigoBarras().trim());

        if (encontrado.isEmpty()) {
            resultado.rejectValue("codigoBarras", "naoencontrado",
                    "Produto não encontrado. Confira o código ou cadastre o item.");
        }
        if (resultado.hasErrors()) {
            return comErro(model, form, encontrado.orElse(null));
        }

        Produto produto = encontrado.get();
        long usuarioId = usuarios.idDoUsuario(autenticacao.getName());

        try {
            BigDecimal saldo;
            String mensagem;
            switch (form.getTipo()) {
                case "ENTRADA" -> {
                    saldo = estoque.registrarEntrada(produto.id(), form.getQuantidade(), usuarioId, "COMPRA");
                    mensagem = "Entrada registrada. Novo saldo: " + formatar(saldo);
                }
                case "AJUSTE" -> {
                    saldo = estoque.registrarAjuste(produto.id(), form.getSaldoContado(), usuarioId,
                            form.getObservacao());
                    mensagem = "Inventário ajustado. Novo saldo: " + formatar(saldo);
                }
                default -> {
                    saldo = estoque.registrarSaida(produto.id(), form.getQuantidade(), usuarioId, "PDV");
                    mensagem = "Saída registrada. Novo saldo: " + formatar(saldo);
                }
            }
            redirect.addFlashAttribute("sucesso", mensagem);
            return "redirect:/movimentacao";
        } catch (RegraNegocioException e) {
            return comErro(model, form, produto, e.getMessage());
        }
    }

    private String comErro(Model model, MovimentacaoForm form, Produto produto) {
        return comErro(model, form, produto, null);
    }

    private String comErro(Model model, MovimentacaoForm form, Produto produto, String mensagem) {
        model.addAttribute("form", form);
        if (produto != null) {
            model.addAttribute("produto", produto);
        }
        model.addAttribute("erro", mensagem == null ? "Confira os dados informados." : mensagem);
        return "movimentacao";
    }

    private String formatar(BigDecimal valor) {
        return valor.stripTrailingZeros().toPlainString();
    }
}
