package com.mrtlptkn.demoapp01;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DemoApp01Application {

    public static void main(String[] args) {
        SpringApplication.run(DemoApp01Application.class, args);
    }

}
