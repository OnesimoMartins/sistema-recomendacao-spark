package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import org.apache.spark.ml.classification.RandomForestClassificationModel;
import org.apache.spark.ml.classification.RandomForestClassifier;
import org.apache.spark.ml.evaluation.MulticlassClassificationEvaluator;
import org.apache.spark.ml.feature.VectorAssembler;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class ModelService {

    public void trainAndEvaluate(Dataset<Row> df) {

        VectorAssembler assembler = new VectorAssembler()
                .setInputCols(new String[]{"idade", "salario_norm"})
                .setOutputCol("features");

        Dataset<Row> data = assembler.transform(df)
                .select("features", "classe");

        Dataset<Row>[] split = data.randomSplit(new double[]{0.7, 0.3});
        Dataset<Row> train = split[0];
        Dataset<Row> test = split[1];

        RandomForestClassifier rf = new RandomForestClassifier()
                .setLabelCol("classe")
                .setFeaturesCol("features");

        RandomForestClassificationModel model = rf.fit(train);

        Dataset<Row> predictions = model.transform(test);

        MulticlassClassificationEvaluator evaluator =
                new MulticlassClassificationEvaluator()
                        .setLabelCol("classe")
                        .setPredictionCol("prediction")
                        .setMetricName("accuracy");

        double accuracy = evaluator.evaluate(predictions);

        System.out.println("Acurácia: " + accuracy);

        predictions.select("classe", "prediction").show();
    }
}
