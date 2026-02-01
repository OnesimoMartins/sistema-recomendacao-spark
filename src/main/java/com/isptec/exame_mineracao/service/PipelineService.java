package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.functions;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
public class PipelineService {

    private final PreprocessingService preprocessing;
    private final EdaService eda;
    private final ModelService modelService;

    @SneakyThrows
    public void run(MultipartFile file){

        Path tempFile = Files.createTempFile("dataset-", ".csv");
        file.transferTo(tempFile.toFile());

        var df = preprocessing.loadAndClean(tempFile);
        eda.run(df);

        df.describe().show();
        //Quantidade de produtos vendidos por país, produto ou mês.
//        df.groupBy("Country").agg(functions.sum("TotalPrice")).show();
//        df.groupBy(functions.month(df.col("InvoiceDate"))).agg(functions.sum("TotalPrice")).show();

                modelService.trainAndEvaluate(df);

        Files.deleteIfExists(tempFile);
    }
}
