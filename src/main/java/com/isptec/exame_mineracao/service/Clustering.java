package com.isptec.exame_mineracao.service;

import org.apache.spark.ml.clustering.KMeans;
import org.apache.spark.ml.clustering.KMeansModel;
import org.apache.spark.ml.feature.VectorAssembler;
import org.apache.spark.ml.fpm.FPGrowth;
import org.apache.spark.ml.fpm.FPGrowthModel;
import org.apache.spark.sql.Column;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.apache.spark.sql.functions.*;

@Component
public class Clustering {

    Dataset<Row> customerClusters;
    private void generateCustomerClusters(Dataset<Row> data) {

        Dataset<Row> rfm = data
                .withColumn("TotalPrice", col("Quantity").multiply(col("UnitPrice")))
                .groupBy("CustomerID")
                .agg(
                        max("InvoiceDate").alias("LastPurchase"),
                        countDistinct("InvoiceNo").alias("Frequency"),
                        sum("TotalPrice").alias("Monetary")
                )
                .withColumn("Recency",
                        datediff(current_timestamp(), col("LastPurchase")));

        var assembler = new VectorAssembler()
                .setInputCols(new String[]{"Recency", "Frequency", "Monetary"})
                .setOutputCol("features");

        Dataset<Row> features = assembler.transform(rfm).na().drop();

        KMeans kMeans = new KMeans().setK(4).setSeed(1L);
        KMeansModel model = kMeans.fit(features);

        customerClusters = model.transform(features);
    }

    public List<Row> getCustomerClusters() {
        return customerClusters.limit(10).collectAsList();
    }
}
