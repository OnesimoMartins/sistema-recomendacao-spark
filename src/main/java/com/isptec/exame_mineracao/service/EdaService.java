package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EdaService {

    public void run(Table data) {
        System.out.println("Resumo estatístico:");
        System.out.println(data.summary());

        double[][] corr = Correlation
                .pearson(data.doubleColumns())
                .toArray();

        System.out.println("Matriz de correlação:");
        System.out.println(Arrays.deepToString(corr));
    }
}
