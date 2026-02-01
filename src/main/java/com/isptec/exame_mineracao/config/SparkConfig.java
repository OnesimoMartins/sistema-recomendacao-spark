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
                .config("spark.driver.memory", "4g")    // Memória do processo principal
                .config("spark.executor.memory", "8g")  // Memória para o processamento da laje
                .config("spark.memory.offHeap.enabled", true)
                .config("spark.memory.offHeap.size", "2g")

//                .config("spark.serializer", "org.apache.spark.serializer.KryoSerializer")
//                .config("spark.kryo.registrationRequired", "false")

                .getOrCreate();
    }
}
