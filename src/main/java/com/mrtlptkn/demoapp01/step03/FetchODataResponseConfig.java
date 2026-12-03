package com.mrtlptkn.demoapp01.step03;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemWriter;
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
    public Job fetchProductJob(JobRepository jobRepository, Step fetchProductStep){
        return  new JobBuilder("fetchProductJob",jobRepository)
                .start(fetchProductStep)
                .build();
    }

}
