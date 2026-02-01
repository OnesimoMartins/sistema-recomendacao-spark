package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.functions;
import org.springframework.stereotype.Service;
import java.util.List;

import static org.apache.spark.sql.functions.col;

@Service
@RequiredArgsConstructor
public class RecomendationService {

    private final PreprocessingService preprocessing;
    private final ModelService modelService;

    private Dataset<Row> customerClusters;
    private Dataset<Row> data;
    private Dataset<Row> associationRules;

    public List<Row> recommendByCustomer(Integer customerId) {

        Row customer = customerClusters
                .filter(col("CustomerID").equalTo(customerId))
                .select("prediction")
                .first();

        int cluster = customer.getInt(0);

        return data
                .join(customerClusters, "CustomerID")
                .filter(col("prediction").equalTo(cluster))
                .groupBy("Description")
                .count()
                .orderBy(col("count").desc())
                .limit(5)
                .collectAsList();
    }

    public List<Row> recommendByProduct(String produto) {
        return modelService.getRules()
                .filter(functions.array_contains(col("antecedent"), produto))
                .orderBy(col("confidence").desc())
                .limit(5)
                .collectAsList();
    }
}
