package com.mrtlptkn.demoapp01.step05.seed;

import com.mrtlptkn.demoapp01.step05.partition.OrderRangePartition;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class MockOrderSeed {

    // müşteriler
    private static  final List<String> CUSTOMERS = List.of("Ahmet","Ayşe","Mehmet","Zeynep","Murat","Aslı","Ali","Emre","Mert");

    private final JdbcTemplate jdbcTemplate;


    public MockOrderSeed(JdbcTemplate jdbcTemplate, OrderRangePartition orderRangePartition){
        this.jdbcTemplate = jdbcTemplate;
    }


    public int seed(int count){

        jdbcTemplate.update("DELETE FROM orders");

        Random random = new Random(50);

        LocalDate startDate = LocalDate.of(2026,12,1);

        List<Object[]> rows = new ArrayList<>(count);

        for(long id=1; id<=count; id++){
            String customer = CUSTOMERS.get(random.nextInt(CUSTOMERS.size()));

            // 48,500 49,600
            BigDecimal amount  = BigDecimal.valueOf(random.nextInt(50000), 2);
            LocalDate orderDate = startDate.plusDays(random.nextInt(30));
            LocalDate runDate = LocalDate.now();
            rows.add(new Object[]{id,customer,amount,java.sql.Date.valueOf(orderDate),java.sql.Date.valueOf(runDate)});
        }

        jdbcTemplate.batchUpdate("INSERT INTO orders(order_id,customer,amount,order_date,runDate) values(?,?,?,?,?)",rows);

        return count;

    }
}
