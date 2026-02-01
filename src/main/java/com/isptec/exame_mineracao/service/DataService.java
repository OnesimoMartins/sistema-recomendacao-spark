package com.isptec.exame_mineracao.service;

import com.isptec.exame_mineracao.config.SystemCsv;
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

    @SneakyThrows
    public Dataset<Row> loadAndClean(Path path){

        Dataset<Row> df = spark.read()
                .option("header", true)
                .option("inferSchema", true)
                .csv(path.toString());

        // remove missing
        df = df.na().drop();

        // removendo linhas duplicadas
        df = df.dropDuplicates();

        // formatação da coluna descrição
        df = df.withColumn(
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
        return df;
    }
}
