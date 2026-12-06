package br.com.girocerto.web;

import br.com.girocerto.domain.Produto;
import br.com.girocerto.repository.MovimentoRepository;
import br.com.girocerto.repository.ProdutoRepository;
import br.com.girocerto.service.RegraNegocioException;
import br.com.girocerto.util.Texto;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    private static final List<String> CATEGORIAS = List.of("RACAO", "PETISCO", "MEDICAMENTO", "HIGIENE", "UTILIDADE");

    private final ProdutoRepository produtos;
    private final MovimentoRepository movimentos;

    public ProdutoController(ProdutoRepository produtos, MovimentoRepository movimentos) {
        this.produtos = produtos;
        this.movimentos = movimentos;
    }

    @ModelAttribute("categorias")
    public List<String> categorias() {
        return CATEGORIAS;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("produtos", produtos.listarAtivos(q));
        model.addAttribute("filtro", q == null ? "" : q);
        return "produtos";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        if (!model.containsAttribute("form")) {
            ProdutoForm form = new ProdutoForm();
            model.addAttribute("form", form);
            model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "form",
                    new BeanPropertyBindingResult(form, "form"));
        }
        model.addAttribute("edicao", false);
        return "produto-form";
    }

    @PostMapping
    public String criar(@Valid @ModelAttribute("form") ProdutoForm form, BindingResult resultado,
                        Model model, RedirectAttributes redirect) {
        validar(form, resultado);
        if (resultado.hasErrors()) {
            return formErro(model, form, false);
        }
        long id = produtos.inserir(form.getCodigoBarras().trim(), Texto.limpar(form.getNome()), form.getCategoria(),
                form.getUnidade(), form.getCusto(), form.getPreco(), form.getSaldoInicial(),
                form.getEstoqueMinimo(), form.getValidade());
        redirect.addFlashAttribute("sucesso", "Produto cadastrado com sucesso.");
        return "redirect:/produtos/" + id + "/historico";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable long id, Model model) {
        Produto produto = produtos.porId(id)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado."));
        ProdutoForm form = new ProdutoForm();
        form.setId(produto.id());
        form.setCodigoBarras(produto.codigoBarras());
        form.setNome(produto.nome());
        form.setCategoria(produto.categoria());
        form.setUnidade(produto.unidade());
        form.setCusto(produto.custo());
        form.setPreco(produto.preco());
        form.setEstoqueMinimo(produto.estoqueMinimo());
        form.setValidade(produto.validade());
        model.addAttribute("form", form);
        model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "form",
                new BeanPropertyBindingResult(form, "form"));
        model.addAttribute("edicao", true);
        return "produto-form";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable long id, @Valid @ModelAttribute("form") ProdutoForm form,
                            BindingResult resultado, Model model, RedirectAttributes redirect) {
        validar(form, resultado);
        if (resultado.hasErrors()) {
            return formErro(model, form, true);
        }
        produtos.atualizar(id, Texto.limpar(form.getNome()), form.getCategoria(), form.getUnidade(),
                form.getCusto(), form.getPreco(), form.getEstoqueMinimo(), form.getValidade());
        redirect.addFlashAttribute("sucesso", "Produto atualizado.");
        return "redirect:/produtos";
    }

    @PostMapping("/{id}/inativar")
    public String inativar(@PathVariable long id, RedirectAttributes redirect) {
        produtos.inativar(id);
        redirect.addFlashAttribute("sucesso", "Produto inativado. O histórico foi preservado.");
        return "redirect:/produtos";
    }

    @GetMapping("/{id}/historico")
    public String historico(@PathVariable long id, Model model) {
        Produto produto = produtos.porId(id)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado."));
        model.addAttribute("produto", produto);
        model.addAttribute("movimentos", movimentos.ultimosDoProduto(id, 20));
        return "produto-historico";
    }

    private void validar(ProdutoForm form, BindingResult resultado) {
        if (produtos.codigoEmUso(form.getCodigoBarras() == null ? "" : form.getCodigoBarras().trim(), form.getId())) {
            resultado.rejectValue("codigoBarras", "duplicado",
                    "Já existe um produto com este código de barras.");
        }
        if (form.isValidadeObrigatoria() && form.getValidade() == null) {
            resultado.rejectValue("validade", "obrigatoria",
                    "Informe a validade para medicamento e petisco.");
        }
    }

    private String formErro(Model model, ProdutoForm form, boolean edicao) {
        model.addAttribute("form", form);
        model.addAttribute("edicao", edicao);
        model.addAttribute("erro", "Revise os campos destacados.");
        return "produto-form";
    }
}
