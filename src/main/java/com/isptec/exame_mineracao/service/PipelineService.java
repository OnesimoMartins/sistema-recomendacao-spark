package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class PipelineService {

    private final PreprocessingService preprocessing;
    private final EdaService eda;
    private final ModelService modelService;

    public void run(MultipartFile file){
        Dataset<Row> df = preprocessing.loadAndClean(file);
        eda.run(df);
        modelService.trainAndEvaluate(df);
    }
}
