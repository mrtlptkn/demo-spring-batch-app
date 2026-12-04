package com.mrtlptkn.demoapp01.step04;

import com.mrtlptkn.demoapp01.step03.CriticalStockProductsDecider;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.support.SimpleFlow;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class SplitJobFlowConfig {


    @Bean
    public ThreadPoolTaskExecutor threadPoolTaskExecutor(){
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(2); // Thread Poolanda 2 thread tahsis etsin
        taskExecutor.setMaxPoolSize(2); // 2 thread kapasitesini aşma
        taskExecutor.setThreadNamePrefix("split-thread-"); // Loglarda main threadden ayrıldığını bu şekilde anlayacağız
        taskExecutor.initialize();
        return  taskExecutor;
    }


    // DailyPrepare -> ImporOrder -> Archive
    @Bean
    public SimpleFlow importJobFlow(Step prepareDailyStep,Step importOrderStepV2, Step archiveStep){
        return new FlowBuilder<SimpleFlow>("importJobFlow")
                .start(prepareDailyStep)
                .next(importOrderStepV2)
                .on("COMPLETED")
                .to(archiveStep)
                .end();
    }

    // FetchProductApi -> alertStep yada reportStep

    @Bean
    public SimpleFlow fetchProductFlow(Step fetchProductStep, Step alertStep, Step reportStep, CriticalStockProductsDecider decider){
        return  new FlowBuilder<SimpleFlow>("fetchProductFlow")
                .start(fetchProductStep)
                .next(decider)
                .on("HIGH_CRITICAL_STOCK")
                .to(alertStep).from(decider)
                .on("NORMAL")
                .to(reportStep)
                .end();
    }
    // 2 farklı akış paralel olarak aynı job içerisinde çalıştırılmak istensin : Senaryo

    // Eğer split işlemi yapacaksak, bu split edilecek akışları start edecek bir step ihtiyacımız var
    @Bean
    public Tasklet startTasklet(){
        return (contribution, chunkContext) ->  {
          return RepeatStatus.FINISHED;
        };
    }

    @Bean
    public Step startStep(JobRepository jobRepository, PlatformTransactionManager platformTransactionManager, Tasklet startTasklet) {
        return  new StepBuilder("startStep",jobRepository).tasklet(startTasklet,platformTransactionManager).build();
    }

    @Bean
    public Job splitJob(
            JobRepository jobRepository,
            Step startStep,
            SimpleFlow fetchProductFlow,
            SimpleFlow importJobFlow,
            ThreadPoolTaskExecutor threadPoolTaskExecutor){

        return  new JobBuilder("splitJob",jobRepository)
                .start(startStep)
                .split(threadPoolTaskExecutor)
                .add(importJobFlow,fetchProductFlow)
                .build()
                .build();
    }

}
