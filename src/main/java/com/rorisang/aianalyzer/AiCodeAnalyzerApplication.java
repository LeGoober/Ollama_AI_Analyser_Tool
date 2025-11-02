package com.rorisang.aianalyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableConfigurationProperties
@EnableAsync
public class AiCodeAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiCodeAnalyzerApplication.class, args);
    }
}
