package com.mrtlptkn.demoapp01.step02;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.NonTransientResourceException;
import org.springframework.batch.item.ParseException;
import org.springframework.batch.item.UnexpectedInputException;
import org.springframework.stereotype.Component;


@Component
@StepScope
public class MockOrderItemReader implements ItemReader<RawOrder> {

    private final RawOrder[] mockData = {
            new RawOrder("1001","Ali","250.55","2026-12-02"),
            new RawOrder("1002","Ahmet","170.55","2026-12-02"),
            new RawOrder("1003","Canan","190.55","2026-12-02"),
            new RawOrder("1004","Hakan","28.55","2026-12-02"),
            new RawOrder("1005","Hande","32.55","2026-12-02"),
            new RawOrder("1006","Hande","45.55","2026-12-02"),
    };

    private  int index = 0;

    @Override
    public RawOrder read() throws Exception, UnexpectedInputException, ParseException, NonTransientResourceException {
        if(index < mockData.length){
            return  mockData[index++]; // veri varsa o anki indexdeki kaydı gönderip index 1 artıtır
        }
        return null; // veri kalmazsa process çalıştırmamak için null gönderir.
    }
}

