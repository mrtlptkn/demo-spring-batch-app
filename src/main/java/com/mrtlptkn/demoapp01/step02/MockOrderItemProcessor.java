package com.mrtlptkn.demoapp01.step02;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ParseException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


// RawOrder tipinde dosyadan okunan verinin Order nesnesine doğru bir şekilde maplenmesinin yapılması

@Component
@StepScope
public class MockOrderItemProcessor implements ItemProcessor<RawOrder,Order> {
    @Override
    public Order process(RawOrder item) throws Exception {
        long id;
        try {
            id = Long.parseLong(item.order_id());
        } catch (Exception e) {
            throw new InvalidOrderException("OrderId parse hatası");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(item.amount().trim());

        } catch (Exception e){
            throw new InvalidOrderException("Order amount parse hatası");
        }
        if(item.customer() == null || item.customer().isBlank()){
            throw  new InvalidOrderException("customer boş veya null hatası");
        }
        LocalDate orderDate;
        try {
            orderDate = LocalDate.parse(item.orderDate().trim(), DateTimeFormatter.ISO_DATE);
        } catch (Exception e) {
            throw new InvalidOrderException("Orderdate parse hatası");
        }
        return new Order(id, item.customer(), amount,orderDate,LocalDate.now());
    }
}
