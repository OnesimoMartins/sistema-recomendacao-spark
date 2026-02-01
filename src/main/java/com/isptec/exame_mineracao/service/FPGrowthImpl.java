package com.isptec.exame_mineracao.service;

import org.apache.spark.ml.fpm.FPGrowth;
import org.apache.spark.ml.fpm.FPGrowthModel;
import org.apache.spark.sql.Column;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.apache.spark.sql.functions.collect_set;

@Component
public class FPGrowthImpl {

    Dataset<Row> associationRules;

    public void generateAssociationRules(Dataset<Row> data) {

        Dataset<Row> transactions = data
                .groupBy("InvoiceNo")
                .agg(collect_set("Description").alias("items"));

        FPGrowth fpGrowth = new FPGrowth()
                .setItemsCol("items")
                .setMinSupport(0.02)
                .setMinConfidence(0.5);

        FPGrowthModel model = fpGrowth.fit(transactions);

        associationRules = model.associationRules()
                .orderBy(new Column("lift").desc());
    }

    public List<Row> getAssociationRules() {
        return associationRules.limit(10).collectAsList();
    }
}
