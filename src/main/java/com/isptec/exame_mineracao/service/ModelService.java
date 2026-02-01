package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import org.apache.spark.ml.classification.RandomForestClassificationModel;
import org.apache.spark.ml.classification.RandomForestClassifier;
import org.apache.spark.ml.evaluation.MulticlassClassificationEvaluator;
import org.apache.spark.ml.feature.VectorAssembler;
import org.apache.spark.ml.fpm.FPGrowth;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.functions;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ModelService {

    public void trainAndEvaluate(Dataset<Row> df) {
        var fpGrowth = new FPGrowth()
                .setItemsCol("items");

       var model = fpGrowth.fit(df);
    }
}
