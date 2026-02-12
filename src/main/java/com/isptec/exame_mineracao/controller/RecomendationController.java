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

    private final String RECOMENDACAO_PRODUTO= "recomendacao-produto";
    private final String RECOMENDACAO_CLIENTE= "recomendacao-cliente";

    @GetMapping("/"+RECOMENDACAO_PRODUTO)
    public String recomendarProduto() {
        return RECOMENDACAO_PRODUTO;
    }
    @GetMapping("/"+RECOMENDACAO_CLIENTE)
    public String recomendarCliente() {
        return RECOMENDACAO_CLIENTE;
    }

    @PostMapping("/"+RECOMENDACAO_PRODUTO)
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

    @PostMapping("/"+RECOMENDACAO_CLIENTE)
    public String recomendarClienteResultado(
            @RequestParam Integer customerId,Model model) {

        System.out.println(" fa= "+customerId);
        var recs = recomendationService.recommendByCustomer(customerId);
        model.addAttribute("customerId", customerId);
        model.addAttribute("recomendacoes", recs);
        return recomendarCliente();
    }

}
