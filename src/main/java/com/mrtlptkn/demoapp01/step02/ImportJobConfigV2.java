package com.mrtlptkn.demoapp01.step02;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.FlatFileParseException;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.backoff.FixedBackOffPolicy;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.BatchUpdateException;
import java.time.LocalDate;

@Configuration
public class ImportJobConfigV2 {
    // Step için gerekli olan reader,processor ve writer adımlarını tanımlamak

    // Hazır reader ve Writer yapılarının kullanımı

    // FlatFileItemReader (1)

    @Bean
    @StepScope
    public FlatFileItemReader<RawOrder> csvItemReader(
            @Value("${batch.input-dir}") String inputDir,
            @Value("#{jobParameters['runDate']}") String runDate
            ){
        return new FlatFileItemReaderBuilder<RawOrder>()
                .name("csvItemReader")
                .resource(new FileSystemResource(Path.of(inputDir,"orders-"+runDate+".csv")))
                .linesToSkip(1)
                .delimited()
                .names("order_id","customer","amount","orderDate")
                .fieldSetMapper(fs -> new RawOrder(
                        fs.readString("order_id"),
                        fs.readString("customer"),
                        fs.readString("amount"),
                        fs.readString("orderDate")
                )).build();

    }

    // Not: Eğer ItemProcessor buradan kullanırsak herhangi bir InvalidOrder Exception fırlatacak bir senaryo yok. Bu sebeple MockOrderItemProcessor Bean kullanacağız.
    @Bean
    @StepScope
    public ItemProcessor<RawOrder,Order> itemProcessorV2(){
        return  item -> {
            return  new Order( Long.parseLong(item.order_id()),item.customer(), new BigDecimal(item.amount()) ,LocalDate.parse(item.orderDate()),LocalDate.now());

        };
    }

    // JdbcBatchItemWriter (2)
    @Bean
    @StepScope
    public JdbcBatchItemWriter<Order> jdbcBatchItemWriter(DataSource dataSource, @Value("#{jobParameters['runDate']}") String runDate){
        return  new JdbcBatchItemWriterBuilder<Order>()
                .dataSource(dataSource)
                .sql("MERGE INTO orders(order_id, customer, amount, order_date, runDate) " +
                        "KEY (order_id) " +
                        "VALUES (:order_id, :customer, :amount, :orderDate, :runDate)")
                .itemSqlParameterSourceProvider(o -> new MapSqlParameterSource()
                        .addValue("order_id",o.order_id())
                        .addValue("customer",o.customer())
                        .addValue("amount",o.amount())
                        .addValue("orderDate",o.orderDate())
                        .addValue("runDate", LocalDate.parse(runDate))
                ).build();
    }


    @Bean
    public Step importOrderStepV2(
            JobRepository jobRepository,
            PlatformTransactionManager platformTransactionManager,
            MockOrderItemProcessor mockOrderItemProcessor,
            FlatFileItemReader<RawOrder> csvItemReader,
            JdbcBatchItemWriter<Order> jdbcBatchItemWriter,
            ImportOrderJobSkipListener importOrderJobSkipListener
            ){

        // Not: Retry işlemleri veri yazma ve işleme gibi süreçlerde devreye alınır.
        // apiden veri çekerken ki kısım ile read kısmını retry ile step ilgilenmez
        // Step sadece process ve write işlemlerin anlık kesintiler yani TransientDataAccessException gibi anlık durumlarda devreye alınmalıdır.

        ExponentialBackOffPolicy retryPolicy = new ExponentialBackOffPolicy();
        retryPolicy.setMaxInterval(3000); // 3s
        retryPolicy.setInitialInterval(100); // ilk rety sonrası ikinci retry 100ms sonra başlasın
        retryPolicy.setMultiplier(2);    // Her retry'da bekleme 2 katına çıkar

        // 100ms, 200ms, 400ms, 800ms, 1200ms, 2400ms, 3000ms

        // Bunu gerçek sistemlerde kullanmayalım sabit olduğundan dolayı her 300ms bir retry isteği yapar. ve aynı anda başka threadlerde retry zorlarsa ciddi bir trafik sıkışıklığı yaratır sistemi kitler.
        //FixedBackOffPolicy fixedBackOffPolicy = new FixedBackOffPolicy();
        //fixedBackOffPolicy.setBackOffPeriod(300); // her 300ms de bir deneme yap

        // Not: Retry Skip öncesi çalışır.

        return  new StepBuilder("importOrderStepV2",jobRepository)
                .<RawOrder,Order>chunk(2,platformTransactionManager) // 2'li size olarak alıcam
                .reader(csvItemReader)
                .processor(mockOrderItemProcessor)
                .writer(jdbcBatchItemWriter)
                .faultTolerant()
                .listener(importOrderJobSkipListener)
                .skip(FlatFileParseException.class) // csvfile okuma durumunda hata
                .skip(BatchUpdateException.class) // Yazma işlemleri hatası
                .skip(DuplicateKeyException.class) // aynı id kaydı yazmaya çalışırsak
                .skip(InvalidOrderException.class) // Process ederken oluşan hataları atlatmak için ekledik.
                .skipLimit(Integer.MAX_VALUE) // kaç kayda kadar atlatma açık kalsın, biz desteklenen maksimum değer kadar bir atlatma yaptık.
                .noSkip(TransientDataAccessException.class) // Veri kaynağına erişim ile ilgili bir exception varsa o kaydı atlatma. Çünkü o kayıt doğru olabilir, veritabanı bağlantısı olmadığı için hata almış olabiliriz.
                .retryLimit(5)
                .retry(TransientDataAccessException.class) // kendi custom Exception sınıflarını fırlattığımız durumlar
                // .retry(FlatFileParseException.class) // dosyayı okuyamıyorum, skip etmeden önce retry çalışacağı için 10 kere dosyayı okumaya çalışır. Boş bir performans hatası
                .backOffPolicy(retryPolicy)
                .build(); // Chunk Oriented Step tanımı
    }


    // Çok fazla kayıt veritabanından yüklenmeyecek ise tüm kayıtları tek seferede okuyup rame almak için mantıklı bir okuma yaklaşımı
    // Eğer kayıt sayısı fazla ise JdbcCursorItemReader yerine JdbcPagedItemReader kullanımı gerekir. Veriler bu durumda veri tabanında pagedSize kadar sayfalı okunur. Her bir okuma istedeğinde db istek atarak parça parça verileri okur.
    // Günlük veri çekme işlemleri gibi filtrelemeye bağlı işlemler için ideal
    // gün sonu raporlarının okunması vs gibi senaryolar.

    @Bean
    @StepScope
    public JdbcCursorItemReader<Order> archiveReader(DataSource dataSource, @Value("#{jobParameters['runDate']}") String runDate){
        LocalDate importDate = LocalDate.parse(runDate);


        return  new JdbcCursorItemReaderBuilder<Order>()
                .name("archiveReader")
                .dataSource(dataSource)
                .sql("SELECT * FROM orders WHERE runDate = ? ORDER BY order_id ")
                .preparedStatementSetter((p) -> p.setObject(1,importDate))
                .rowMapper((rs,rowNumber) -> new Order(
                   rs.getLong("order_id"),
                   rs.getString("customer"),
                   rs.getBigDecimal("amount"),
                   rs.getObject("order_date", LocalDate.class),
                   rs.getObject("runDate", LocalDate.class)
                )).build();
    }


    @Bean
    @StepScope
    public FlatFileItemWriter<Order> archiveWriter(@Value("#{jobParameters['runDate']}") String runDate, @Value("${batch.archive-dir}") String path){
        return  new FlatFileItemWriterBuilder<Order>()
                .name("archiveWriter")
                .resource(new FileSystemResource(Path.of(path,"orders-"+ runDate+ ".csv"))).delimited()
                .delimiter(",")
                .names("order_id","customer","amount","orderDate","runDate")
                .build();
    }

    @Bean
    public Step archiveStep(
            JobRepository jobRepository,
            PlatformTransactionManager platformTransactionManager,
            JdbcCursorItemReader<Order> archiveReader,
            FlatFileItemWriter<Order> archiveWriter,
            ArchiveItemReaderListener archiveItemReaderListener

    ) {
        return new StepBuilder("archiveStep",jobRepository)
                .<Order,Order>chunk(2,platformTransactionManager)
                .reader(archiveReader)
                .writer(archiveWriter)
                .listener(archiveItemReaderListener)
                //.faultTolerant()
                //.skipLimit(Integer.MAX_VALUE)
                //.skip(Exception.class) // genel sınıflar kullanmak tehlikeli
                .build();
    }

    // Sequential Flow oldu.
    @Bean
    public Job importOrderJobV2(
            JobRepository jobRepository,
            Step  importOrderStepV2,
            Step archiveStep,
            ImportJobListener importJobListener
    ){
        return  new JobBuilder("importOrderJobV2",jobRepository)
                //.preventRestart() -> Job Restart için kapatır. Default restart açıktır.
                .listener(importJobListener)
                .start(importOrderStepV2)
                .next(archiveStep)
                //.on("FAILED")
                //.to(archiveStep).end()
                .build();
    }

    // start(StepA).next(StepB).build(); -> StepA başla StepA completed olunca StepB geç -> Sıralı Akış. StepB failed olması ile StepA ilgilenmez. StepA veya StepB failed olduğu durumda job yeniden restart edilebilir. Herhangi bir step hatasında job Failed olarak işaretlenir.

    // start(StepA).on("FAILED").to(StepB).end().build() -> bu şekilde yazarsak StepA hata alması durumda StepB geçiliş akış koşullu olarak StepB bırakılır, Step B başarılı olursa artık süreç burada sonlanır. Bundan dolayı Step A abonded olarak terkedilmiş olarak işaretledi. Yeniden çalıştırınca sadec StepB failed ise kaldığı yerden devam eder. Eğer StepB completed ise Job Already Exitst hatası alırız.



}
