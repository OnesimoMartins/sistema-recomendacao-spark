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
    public Dataset<Row> loadAndClean(Path path){


        Dataset<Row> df = spark.read()
                .option("header", true)
                .option("inferSchema", true)
                .csv(path.toString());

        // remove missing
        df = df.na().drop();

        // removerdo linhas duplicadas
        df = df.dropDuplicates();

        // normalização simples
//        if (Arrays.asList(df.columns()).contains("salario")) {
//            df = df.withColumn(
//                    "salario_norm"
//            ).col("salario").divide(100);
//        }

        df.show(20);
        return df;
    }
}
