package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor

public class PipelineService {
    private final PreprocessingService preprocessing;
    private final EdaService eda;
    private final ModelService modelService;

    public void run(MultipartFile file) throws Exception {
        Table data = preprocessing.loadAndClean(file);
        eda.run(data);
        modelService.trainAndEvaluate(data);
    }
}
