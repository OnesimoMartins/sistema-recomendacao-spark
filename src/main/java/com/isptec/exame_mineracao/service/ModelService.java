package com.isptec.exame_mineracao.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.spark.ml.fpm.FPGrowth;
import org.apache.spark.ml.fpm.FPGrowthModel;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Service;

import static org.apache.spark.sql.functions.col;
import static org.apache.spark.sql.functions.collect_set;

@Service
@RequiredArgsConstructor
public class ModelService {

    private Dataset<Row> transactions;

    @Getter
    private FPGrowthModel model;

    @Getter
    private Dataset<Row> rules;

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

        model = fpGrowth.fit(transactions);

//        model.write().overwrite().save("models/fpgrowth");

        rules = model.associationRules();

        rules.orderBy(col("lift").desc()).limit(20).show(false);
//        rules.show(false);
    }
}
