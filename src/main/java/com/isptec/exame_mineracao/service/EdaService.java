package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EdaService {

    public void run(Dataset<Row> df) {

//        System.out.println("Resumo estatístico:");
//        df.describe().show();
//
//        System.out.println("Distribuição da variável alvo:");
//        df.groupBy("classe").count().show();
    }
}
