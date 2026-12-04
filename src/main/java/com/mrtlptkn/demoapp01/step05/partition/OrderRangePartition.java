package com.mrtlptkn.demoapp01.step05.partition;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

// Bölümleme algoritmasını burada yazıyoruz
// partition-0 -> minId, maxId,partitionName -> 1. 100.000 partition-0 101.000 200.000 arası parition-2
// ExecutionContext nesnesinde işlem yaparken geçici bilgileri saklayabiliriz.
// gridSize ilede bu işlemin kaç farklı thread bölüneceğini belirleyeceğiz.

@Component
@StepScope
public class OrderRangePartition implements Partitioner {

    private final JdbcTemplate jdbcTemplate;

    public OrderRangePartition(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Map<String, ExecutionContext> partition(int gridSize) {

        Map<String, ExecutionContext> partitions = new HashMap<>();

        Long minId = jdbcTemplate.queryForObject("SELECT MIN(order_id) FROM orders", Long.class);
        Long maxId = jdbcTemplate.queryForObject("SELECT MAX(order_id) FROM orders", Long.class);

        if(minId == null || maxId == null){
            return  partitions;
        }

        long totalRecords = maxId - minId + 1; // toplam kayıt sayısı
        long partitionSize = (long) Math.ceil((double) totalRecords/gridSize);

        // gridSize: 10 adet Thread
        // totalRecords: 95 adet
        // partitionSize: 1-10 .... 5 tane veri dışarda kaldı (aşağı yuvarlarsak)
        // partitionSize:
        // partition-0 1-10, partition-1 11-20 partition2 21-30

        int index = 0;

        for(long start=minId; start<=maxId; start+= partitionSize,index++){
            ExecutionContext context = new ExecutionContext();
            String partitionName = "partition-"+index;
            context.putLong("minId",start); // 1
            context.putLong("maxId",Math.min(start + partitionSize - 1, maxId)); // 10
            context.putString("partitionName", partitionName);

            partitions.put(partitionName,context);
        }

        return partitions;
    }
}
