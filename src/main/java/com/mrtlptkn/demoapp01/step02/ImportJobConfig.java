package com.mrtlptkn.demoapp01.step02;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class ImportJobConfig {
    // Step için gerekli olan reader,processor ve writer adımlarını tanımlamak
    @Bean
    public Step importOrderStep(
            JobRepository jobRepository,
            PlatformTransactionManager platformTransactionManager,
            MockOrderItemProcessor mockOrderItemProcessor,
            MockOrderItemReader mockOrderItemReader,
            MockOrderItemWriter mockOrderItemWriter
            ){
        return  new StepBuilder("importOrderStep",jobRepository)
                .<RawOrder,Order>chunk(2,platformTransactionManager) // 2'li size olarak alıcam
                .reader(mockOrderItemReader)
                .processor(mockOrderItemProcessor)
                .writer(mockOrderItemWriter).build(); // Chunk Oriented Step tanımı
    }
    @Bean
    public Job importOrderJob(
            JobRepository jobRepository,
            Step  importOrderStep){
        return  new JobBuilder("importOrderJob",jobRepository)
                //.preventRestart() -> Job Restart için kapatır. Default restart açıktır.
                .start(importOrderStep)
                .build();
    }
}
