package com.isptec.exame_mineracao.controller;

import com.isptec.exame_mineracao.service.PipelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class UploadController {

    private final PipelineService pipelineService;

    @GetMapping("/")
    public String index() {
        return "upload";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file,
                         Model model) throws Exception {

        pipelineService.run(file);
        model.addAttribute("message", "Processamento concluído com sucesso!");
        return "upload";
    }
}
