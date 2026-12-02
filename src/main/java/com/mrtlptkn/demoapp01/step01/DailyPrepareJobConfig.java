package com.mrtlptkn.demoapp01.step01;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

// Konfig dosyalarında job ve step tanımları yapılır


@Configuration
public class DailyPrepareJobConfig {



    @Bean
    public Step prepareDailyStep(
            JobRepository jobRepository,
            PlatformTransactionManager platformTransactionManager,
            DailyPrepareTasklet dailyPrepareTasklet){
        return  new StepBuilder("prepareDailyStep",jobRepository)
                .tasklet(dailyPrepareTasklet,platformTransactionManager)
                .build();
    }

    // Job olmadan step çalışmaz
    // Job Steplerin yer tutucusu
    @Bean
    public Job prepareDailyJob(Step prepareDailyStep,JobRepository jobRepository){
        return new JobBuilder("prepareDailyJob",jobRepository)
                .start(prepareDailyStep)
                .build();
    }


}
