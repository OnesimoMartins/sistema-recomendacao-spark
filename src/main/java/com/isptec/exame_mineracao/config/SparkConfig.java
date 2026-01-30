package com.isptec.exame_mineracao.config;

import org.apache.hadoop.shaded.javax.servlet.SingleThreadModel;
import org.apache.spark.sql.SparkSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SparkConfig {
    @Bean
    public SparkSession sparkSession() {
        return SparkSession.builder()
                .appName("ML-Pipeline")
                .master("local[*]")
                .getOrCreate();
    }
}
