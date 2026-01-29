package com.isptec.exame_mineracao.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class PreprocessingService {

    public Table loadAndClean(MultipartFile file) throws Exception {
        Table table = Table.read().csv(file.getInputStream());

        table = table.dropRowsWithMissingValues();

        if (table.columnNames().contains("salario")) {
            table.doubleColumn("salario").normalize();
        }

        return table;
    }
}
