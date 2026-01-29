package com.isptec.exame_mineracao.model;

import lombok.SneakyThrows;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ModelMetrics implements RowMapper<ModelMetrics> {

    @Override
    @SneakyThrows
    public ModelMetrics mapRow(ResultSet rs, int rowNum) {
        return null;
    }
}
