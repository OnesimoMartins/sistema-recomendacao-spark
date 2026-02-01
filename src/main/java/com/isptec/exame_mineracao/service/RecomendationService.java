package com.isptec.exame_mineracao.service;

import com.isptec.exame_mineracao.config.SystemCsv;
import lombok.RequiredArgsConstructor;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.functions;
import org.springframework.stereotype.Service;
import java.util.List;

import static org.apache.spark.sql.functions.col;

@Service
@RequiredArgsConstructor
public class RecomendationService {

    private final DataService dataService;
    private final ModelService modelService;

    public List<Row> recommendByCustomer(Integer customerId) {

        Row customer = modelService.getCustomerClusters()
                .filter(col(SystemCsv.Columns.CUSTOMER_ID)
                        .equalTo(customerId))
                .select("prediction")
                .first();

        int cluster = customer.getInt(0);

        var data = dataService.getDataset().alias("d");
        var clusters = modelService.getCustomerClusters().alias("c");

        return data.join(clusters, col("d.CustomerID").equalTo(col("c.CustomerID")))
                .filter(col("c.prediction").equalTo(cluster))
                .groupBy(col("d.Description"))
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
