package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class ModelService {

    public void trainAndEvaluate(Table data) {

        // supondo que a última coluna seja a variável alvo
        int targetIndex = data.columnCount() - 1;

        double[][] x = data.dropColumns(targetIndex).as().doubleMatrix();
        int[] y = data.intColumn(targetIndex).asIntArray();

        int split = (int) (x.length * 0.7);

        double[][] xTrain = Arrays.copyOfRange(x, 0, split);
        int[] yTrain = Arrays.copyOfRange(y, 0, split);

        double[][] xTest = Arrays.copyOfRange(x, split, x.length);
        int[] yTest = Arrays.copyOfRange(y, split, y.length);

        RandomForest model = RandomForest.fit(xTrain, yTrain);

        int[] pred = model.predict(xTest);

        double accuracy = Accuracy.of(yTest, pred);
        System.out.println("Acurácia: " + accuracy);
    }
}
