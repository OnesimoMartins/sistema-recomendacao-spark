package com.isptec.exame_mineracao.controller;

import com.isptec.exame_mineracao.service.PipelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;


@Controller
@RequiredArgsConstructor
public class ResultsController {

    private final PipelineService pipelineService;

    @GetMapping("/resultados")
    public String resultados(Model model) {

//        model.addAttribute("rules", sparkService.getAssociationRules());
//        model.addAttribute("clusters", sparkService.getCustomerClusters());

        return "resultados";
    }
}
