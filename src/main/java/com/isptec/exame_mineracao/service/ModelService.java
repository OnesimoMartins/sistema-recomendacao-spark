package com.isptec.exame_mineracao.service;

import com.isptec.exame_mineracao.config.SystemCsv;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.ml.clustering.KMeans;
import org.apache.spark.ml.clustering.KMeansModel;
import org.apache.spark.ml.feature.VectorAssembler;
import org.apache.spark.ml.fpm.FPGrowth;
import org.apache.spark.ml.fpm.FPGrowthModel;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Service;

import org.apache.spark.ml.linalg.Vectors;
import org.apache.spark.mllib.linalg.Vector;
import org.apache.spark.api.java.JavaRDD;

import java.util.List;

import static org.apache.spark.sql.functions.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModelService {

    private Dataset<Row> transactions;

    @Getter
    private Dataset<Row> rules;

    @Getter
    private Dataset<Row> customerClusters;

    @SneakyThrows
    public void trainAndEvaluate(Dataset<Row> df) {

        transactions = df
                .groupBy("InvoiceNo")
                .agg(collect_set("Description").alias("items"));

        var fpGrowth = new FPGrowth()
                .setItemsCol("items")
                .setMinSupport(0.001)
                .setMinConfidence(0.1);

        var model = fpGrowth.fit(transactions);

        model.write().overwrite().save("models/fpgrowth");

        rules = model.associationRules();
        rules.orderBy(col("lift").desc())
                .limit(20).show(false);

        log.info("Model: Produtos treinado com sucesso");

        generateCustomerClusters(df);
    }

    private void generateCustomerClusters(Dataset<Row> data) {

        // 1️⃣ Converter InvoiceDate para Timestamp
        Dataset<Row> cleanData = data
                .withColumn("InvoiceDateTS",
                        to_timestamp(col("InvoiceDate"), "M/d/yyyy H:mm"))
                .filter(col("InvoiceDateTS").isNotNull())
                .filter(col("Quantity").gt(0))
                .filter(col("UnitPrice").gt(0))
                .filter(col("CustomerID").isNotNull());

        // 2️⃣ Calcular RFM
        Dataset<Row> rfm = cleanData
                .withColumn("TotalPrice", col("Quantity").multiply(col("UnitPrice")))
                .groupBy("CustomerID")
                .agg(
                        max("InvoiceDateTS").alias("LastPurchase"),
                        countDistinct("InvoiceNo").alias("Frequency"),
                        sum("TotalPrice").alias("Monetary")
                )
                .withColumn("Recency", datediff(current_timestamp(), col("LastPurchase")))
                .na().drop(); // remove nulls

        // 3️⃣ Garantir que todas as colunas são do tipo Double
        Dataset<Row> rfmDouble = rfm
                .withColumn("Recency", col("Recency").cast("double"))
                .withColumn("Frequency", col("Frequency").cast("double"))
                .withColumn("Monetary", col("Monetary").cast("double"));

        // 4️⃣ Montar vetor de features
        VectorAssembler assembler = new VectorAssembler()
                .setInputCols(new String[]{"Recency", "Frequency", "Monetary"})
                .setOutputCol("features");

        Dataset<Row> features = assembler.transform(rfmDouble);

        // 5️⃣ Aplicar KMeans
        KMeans kmeans = new KMeans()
                .setK(4)
                .setSeed(1L)
                .setFeaturesCol("features")
                .setPredictionCol("prediction");

        KMeansModel model = kmeans.fit(features);

        // 6️⃣ Salvar clusters no atributo
        customerClusters = model.transform(features);
        customerClusters.cache();
    }
}
