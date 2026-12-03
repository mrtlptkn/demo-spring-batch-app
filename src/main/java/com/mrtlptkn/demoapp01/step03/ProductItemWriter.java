package com.mrtlptkn.demoapp01.step03;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.List;
import java.util.stream.Collectors;

@Component
@StepScope
public class ProductItemWriter implements ItemWriter<ProductDto> {

    private final DataSource dataSource;

    public ProductItemWriter(DataSource dataSource){
        this.dataSource = dataSource;
    }


    @Override
    public void write(Chunk<? extends ProductDto> chunk) throws Exception {

        // eğer custom implementasyon varsa write methodu içerisinde belirli kurallar dahilinde yazma işlemleri yönetilebilir.

        // Burada kritik stokllu ürünleri eledik. Veritabanına aktarmadık.
        // non-critical-filtresi
//        List<ProductDto> filteredData = chunk.getItems().stream().filter(x-> x.UnitsInStock() > 10).collect(Collectors.toUnmodifiableList());




        JdbcBatchItemWriter<ProductDto> writer = new JdbcBatchItemWriterBuilder<ProductDto>().sql("INSERT INTO non_criticals_products(ProductName,UnitPrice,UnitsInStock,runDate) values(?,?,?,?)")
                .itemPreparedStatementSetter(new ProductEntityItemSetter())
                .dataSource(dataSource).build();

        //writer.write(new Chunk<>(filteredData)); // filtered olarak nesneyi yazdırmak sayaçları bozar
        writer.write(chunk);

    }
}
