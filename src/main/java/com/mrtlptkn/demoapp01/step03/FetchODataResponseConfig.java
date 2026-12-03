package com.mrtlptkn.demoapp01.step03;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.client.RestClient;

@Configuration
public class FetchODataResponseConfig {

    private final RestClient restClient;
    private static  final Logger logger = LoggerFactory.getLogger(FetchODataResponseConfig.class);

    public FetchODataResponseConfig(RestClient.Builder builder){
        this.restClient = builder.build();
    }


    @Bean
    @StepScope
    public ODataPagedItemReader<ProductDto> productItemReader(){
        return  new ODataPagedItemReader<>(restClient,"https://services.odata.org/northwind/northwind.svc/Products",10,
                new ParameterizedTypeReference<ODataResponse<ProductDto>>() {});
    }

    @Bean
    @StepScope
    public ItemWriter<ProductDto> productItemWriterV1() {
        return  items -> {
            logger.info(" items size {}", items.size());
        };
    }

    @Bean
    public Step fetchProductStep(
            JobRepository jobRepository,
            PlatformTransactionManager platformTransactionManager,
            ODataPagedItemReader<ProductDto> productItemReader,
            ProductItemProcessor productItemProcessor,
            ProductItemWriter productItemWriter
            //ItemWriter<ProductDto> productItemWriter
    ){
        return new StepBuilder("fetchProductStep",jobRepository)
                .<ProductDto,ProductDto>chunk(5,platformTransactionManager)
                .reader(productItemReader)
                .processor(productItemProcessor)
                .writer(productItemWriter)
                .build();
    }

    @Bean
    public Tasklet alertTasklet(){
        return (contribution, chunkContext) -> {
            logger.info("Critical Stock Product Exists");
            return RepeatStatus.FINISHED;
        };
    }

    @Bean
    public Step alertStep(JobRepository jobRepository, PlatformTransactionManager platformTransactionManager, Tasklet alertTasklet){
        return  new StepBuilder("alertStep",jobRepository)
                .tasklet(alertTasklet,platformTransactionManager).build();
    }

    @Bean
    public Tasklet reportTasklet(){
        return (contribution, chunkContext) -> {
          logger.info("Critical Stock Product Not Exists");
          return RepeatStatus.FINISHED;
        };
    }

    @Bean
    public Step reportStep(JobRepository jobRepository, PlatformTransactionManager platformTransactionManager, Tasklet reportTasklet){
        return  new StepBuilder("reportStep",jobRepository)
                .tasklet(reportTasklet,platformTransactionManager).build();
    }

    // Taskletler tek başına başına çalışamaz Step ihtiyaçları var.

    // Job Flow bir Karar verici Decider nesne ile yönetmemizi sağlıyor.

    @Bean
    public Job fetchProductJob(
            JobRepository jobRepository,
            Step fetchProductStep,
            CriticalStockProductsDecider criticalStockProductsDecider,
            Step reportStep,
            Step alertStep){
        return  new JobBuilder("fetchProductJob",jobRepository)
                .start(fetchProductStep)
                .next(criticalStockProductsDecider)
                .on("HIGH_CRITICAL_STOCK")
                .to(alertStep)
                .from(criticalStockProductsDecider) // tekrar decider dönüp farklı bir case göre ilerletmek için akışı from kulanılır.
                //.on("ERROR").fail() // Eğer decider içerisinde bir servise bağlanıp hata aldığımızda akışların devam edebilmesi için FlowExecutionStatus("ERROR") state olarak verilebilir. Bu gelince akış fail edildisin diye fail() ile akıştan çıkılabilir.
                .on("NORMAL")
                .to(reportStep)
                .end()
                .build();
    }

}
