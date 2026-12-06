package br.com.girocerto.web;

import br.com.girocerto.service.RelatorioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class RelatorioController {

    private final RelatorioService relatorios;

    public RelatorioController(RelatorioService relatorios) {
        this.relatorios = relatorios;
    }

    @GetMapping("/relatorio")
    public String relatorio(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            Model model) {

        LocalDate dataFim = fim == null ? LocalDate.now() : fim;
        LocalDate dataInicio = inicio == null ? dataFim.withDayOfMonth(1) : inicio;
        if (dataInicio.isAfter(dataFim)) {
            LocalDate troca = dataInicio;
            dataInicio = dataFim;
            dataFim = troca;
        }

        model.addAttribute("relatorio", relatorios.gerar(dataInicio, dataFim));
        model.addAttribute("inicio", dataInicio);
        model.addAttribute("fim", dataFim);
        return "relatorio";
    }
}
