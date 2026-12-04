package com.mrtlptkn.demoapp01.step05.partition;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.partition.PartitionHandler;
import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.core.partition.support.TaskExecutorPartitionHandler;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class PartitionJobConfig {


    @Bean
    public ThreadPoolTaskExecutor taskExecutor(@Value("${batch.partition.gridSize}") int gridSize){
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setMaxPoolSize(gridSize);
        taskExecutor.setCorePoolSize(gridSize);
        taskExecutor.setThreadNamePrefix("partitioning-");
        taskExecutor.initialize();

        return taskExecutor;
    }

    // Her bir partition için bu tasklet ayrı ayrı çalışır
    // partition sayısı kadar stepExecutionContext atılan partition sayısı kadar workerStepler bu taskleti çalıştırır.
    @Bean
    @StepScope
    public Tasklet orderPartitionTasklet(
            @Value("#{stepExecutionContext['minId']}") Long minId,
            @Value("#{stepExecutionContext['maxId']}") Long maxId,
            @Value("#{stepExecutionContext['partitionName']}") String partitionName,
            @Value("#{jobParameters['runDate']}") String runDate,
            JdbcTemplate jdbcTemplate
            ) {
        return (contribution, chunkContext) ->  {

            try {

                jdbcTemplate.update("DELETE FROM customer_totals WHERE partition_name = ?", partitionName);

                String sqlQuery = """
                        INSERT INTO customer_totals (run_date, customer, partition_name, total_amount)
                        SELECT CAST(? AS DATE), customer, CAST(? AS VARCHAR(20)), SUM(amount)
                        FROM orders
                        WHERE order_id BETWEEN ? AND ?
                        GROUP BY customer
                        """;
                int writeCount = jdbcTemplate.update(sqlQuery, runDate, partitionName, minId, maxId);

                contribution.incrementWriteCount(writeCount); // ne kadar yazma yaptıysak sayaçtan bunu güncelledik.

            } catch (Exception e) {
                throw new RuntimeException(e);
            }

           return RepeatStatus.FINISHED;

        };
    }


    // Şu aşamada workStep kaç parçaya bölüneceğini bilmiyoruz.
    @Bean
    public Step workerStep(JobRepository jobRepository, PlatformTransactionManager platformTransactionManager, Tasklet orderPartitionTasklet) {
        return new StepBuilder("workerStep",jobRepository).tasklet(orderPartitionTasklet,platformTransactionManager).build();
    }

    // Hangi stepi kaç parçaya böleceği ile ilgilenir
    @Bean
    public PartitionHandler orderRangePartitionHandler(
            ThreadPoolTaskExecutor taskExecutor,
            Step workerStep,
            @Value("${batch.partition.gridSize}") int gridSize
    ){
        TaskExecutorPartitionHandler handler = new TaskExecutorPartitionHandler();
        handler.setGridSize(gridSize); // bu kadar adet
        handler.setTaskExecutor(taskExecutor); // bu thread ayarları ile
        handler.setStep(workerStep); // bu step içindeki kodu otomatik olarak split et.
        return  handler;
    }

    // masterMain -> mainStep -> workerStepler bu step Start edilmesi ile çalışacak.
    // burada ise masterStep hangi partition Nesnesi ile bölümleme yapacağını söyleriz
    @Bean
    public Step masterStep(JobRepository jobRepository,
                           Partitioner orderRangePartition,
                           PartitionHandler orderRangePartitionHandler) {
        return new StepBuilder("masterStep",jobRepository)
                .partitioner("workerStep",orderRangePartition)
                .partitionHandler(orderRangePartitionHandler).build();
    }

    // Uyarı: Süreç workerSteplerden başlamaz, masterStep üzerinden belirlenen Partition algoritması ile orderRangePartitionHandler üzerinden parçalama yapılır.

    @Bean
    public Job partitionJob(
            JobRepository jobRepository,
            Step masterStep){
        return new JobBuilder("partitionJob",jobRepository)
                .start(masterStep)
                .build();
    }

}
