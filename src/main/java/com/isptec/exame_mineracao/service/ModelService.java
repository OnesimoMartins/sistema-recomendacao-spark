package com.isptec.exame_mineracao.service;

import com.isptec.exame_mineracao.config.SystemCsv;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.spark.ml.clustering.KMeans;
import org.apache.spark.ml.clustering.KMeansModel;
import org.apache.spark.ml.feature.VectorAssembler;
import org.apache.spark.ml.fpm.FPGrowth;
import org.apache.spark.ml.fpm.FPGrowthModel;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Service;

import static org.apache.spark.sql.functions.*;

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
//                .setMinSupport(0.01)
                .setMinSupport(0.001)
                .setMinConfidence(0.1);

       var model = fpGrowth.fit(transactions);

//        model.write().overwrite().save("models/fpgrowth");

        rules = model.associationRules();
        rules.orderBy(col("lift").desc())
                .limit(20).show(false);

        generateCustomerClusters(df);
    }

    private void generateCustomerClusters(Dataset<Row> data) {

        var rfm = data
                .withColumn("TotalPrice", col("Quantity").multiply(col("UnitPrice")))
                .groupBy("CustomerID")
                .agg(
                        max(SystemCsv.Columns.INVOICE_DATE).alias("LastPurchase"),
                        countDistinct("InvoiceNo").alias("Frequency"),
                        sum("TotalPrice").alias("Monetary")
                )
                .withColumn("Recency",
                        datediff(current_timestamp(), col("LastPurchase")));

        var assembler = new VectorAssembler()
                .setInputCols(new String[]{"Recency", "Frequency", "Monetary"})
                .setOutputCol("features");

        var features = assembler.transform(rfm).na().drop();

        var kMeans = new KMeans().setK(4).setSeed(1L);
        var model = kMeans.fit(features);

        customerClusters = model.transform(features);
    }
}
