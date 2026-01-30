package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class PreprocessingService {

    private final SparkSession spark;

    @SneakyThrows
    public Dataset<Row> loadAndClean(MultipartFile file){

        Path temp = Files.createTempFile("upload-", ".csv");
        Files.write(temp, file.getBytes());

        Dataset<Row> df = spark.read()
                .option("header", true)
                .option("inferSchema", true)
                .csv(temp.toString());

        // remove missing
        df = df.na().drop();

        // normalização simples
//        if (Arrays.asList(df.columns()).contains("salario")) {
//            df = df.withColumn(
//                    "salario_norm"
//            ).col("salario").divide(100);
//        }

        return df;
    }
}
