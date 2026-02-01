package com.isptec.exame_mineracao.service;

import com.isptec.exame_mineracao.config.SystemCsv;
import lombok.Getter;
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

import static org.apache.spark.sql.functions.col;
import static org.apache.spark.sql.functions.trim;

@Service
@RequiredArgsConstructor
public class DataService {

    private final SparkSession spark;

    @Getter
    private Dataset<Row> dataset;

    @SneakyThrows
    public Dataset<Row> loadAndClean(Path path){

        dataset = spark.read()
                .option("header", true)
                .option("inferSchema", true)
                .csv(path.toString());

        // remove missing
        dataset = dataset.na().drop();

        // removendo linhas duplicadas
        dataset = dataset.dropDuplicates();

        // formatação da coluna descrição
        dataset = dataset.withColumn(
                SystemCsv.Columns.DESCRIPTION,
                trim(col(SystemCsv.Columns.DESCRIPTION))
        );

        // normalização simples
//        if (Arrays.asList(df.columns()).contains("salario")) {
//            df = df.withColumn(
//                    "salario_norm"
//            ).col("salario").divide(100);
//        }

//        df.show(20);
        return dataset;
    }
}
