package com.mrtlptkn.demoapp01.step02;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@StepScope
public class MockOrderItemWriter implements ItemWriter<Order> {

    private static final Logger logger = LoggerFactory.getLogger(MockOrderItemWriter.class);

    // MERGE: aynı order_id daha önce yazıldıysa güncellenir, yoksa eklenir.
    // Böylece job restart edildiğinde aynı kayıt ikinci kez eklenmez (duplicate key hatası olmaz).
    private static final String UPSERT_ORDER_SQL = """
            MERGE INTO orders (order_id, customer, amount, order_date, runDate)
            KEY (order_id)
            VALUES (?, ?, ?, ?, ?)
            """;

    private final JdbcTemplate jdbcTemplate;

    public MockOrderItemWriter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void write(Chunk<? extends Order> chunk) throws Exception {
        // chunksize kadar veri write edilir
        List<Object[]> args = chunk.getItems().stream()
                .map(order -> new Object[]{
                        order.order_id(),
                        order.customer(),
                        order.amount(),
                        order.orderDate(),
                        order.runDate()
                })
                .toList();

        if (args.isEmpty()) {
            return;
        }

        // Tek seferde chunk'taki tüm kayıtları batch olarak veritabanına yazar
        jdbcTemplate.batchUpdate(UPSERT_ORDER_SQL, args);
        logger.info("{} adet sipariş veritabanına yazıldı", args.size());
    }
}
