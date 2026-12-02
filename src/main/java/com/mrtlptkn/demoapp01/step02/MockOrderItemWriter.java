package com.mrtlptkn.demoapp01.step02;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@StepScope
public class MockOrderItemWriter implements ItemWriter<Order> {

    private final Logger logger = LoggerFactory.getLogger(MockOrderItemWriter.class);
    // private final JdbcTemplate jdbcTemplate;
//     public MockOrderItemWriter(JdbcTemplate jdbcTemplate){
//        this.jdbcTemplate = jdbcTemplate;
//     }

    @Override
    public void write(Chunk<? extends Order> chunk) throws Exception {
        // chunksize kadar veri write edilir
        List<? extends  Order> orders = chunk.getItems();

//        List<Object[]> args = orders.stream().map()
//        jdbcTemplate.batchUpdate("",args);

        for(Order order:orders){
            logger.info("orderId: {}, müşteri: {}",order.order_id(),order.customer());
        }
    }
}
