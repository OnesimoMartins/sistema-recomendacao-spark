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

import static org.apache.spark.sql.functions.*;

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

        dataset = dataset
                .withColumn(
                        SystemCsv.Columns.INVOICE_DATE,
                        to_timestamp(
                                col(SystemCsv.Columns.INVOICE_DATE),
                                "M/d/yyyy H:mm"
                        )
                )

                .filter(col(SystemCsv.Columns.INVOICE_DATE).isNotNull())
                .filter(col("Quantity").gt(0))
                .filter(col("UnitPrice").gt(0))
                .filter(col(SystemCsv.Columns.CUSTOMER_ID).isNotNull());


        dataset.write()
                .format("jdbc")
                .option("url", "jdbc:postgresql://localhost:5432/exame-mineracao")
                .option("dbtable", "dataset_clean")
                .option("user", "postgres")
                .option("password", "postgres")
                .mode("overwrite")
                .save();

        return dataset;
    }
}
