package com.isptec.exame_mineracao.controller;

import com.isptec.exame_mineracao.service.RecomendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Locale;


@Controller
@RequiredArgsConstructor
public class RecomendationController {

    private final RecomendationService recomendationService;

    @GetMapping("/recomendacao-produto")
    public String recomendarProduto() {
        return "recomendacao-produto";
    }
    @GetMapping("/recomendacao-cliente")
    public String recomendarCliente() {
        return "recomendacao-cliente";
    }

    @PostMapping("/produto")
    public String recomendarProdutoResultado(@RequestParam String produto,
                                             Model model) {
        produto = produto.trim().toUpperCase();

        var recs = recomendationService.recommendByProduct(produto);
        model.addAttribute("produto", produto);
        model.addAttribute("recomendacoes", recs);

        System.out.println(produto);
        recs.forEach(System.out::println);

        return recomendarProduto();
    }

    @PostMapping("/cliente")
    public String recomendarClienteResultado(
            @RequestParam Integer customerId,Model model) {

        System.out.println(" fa= "+customerId);
        var recs = recomendationService.recommendByCustomer(customerId);
        model.addAttribute("customerId", customerId);
        model.addAttribute("recomendacoes", recs);
        return recomendarCliente();
    }

}
