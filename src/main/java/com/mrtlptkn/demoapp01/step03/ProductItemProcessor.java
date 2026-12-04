package com.mrtlptkn.demoapp01.step03;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
@StepScope
public class ProductItemProcessor implements ItemProcessor<ProductDto,ProductDto> {

    @Override
    public ProductDto process(ProductDto item) throws Exception {

        if(item.UnitsInStock() > 10) // Non-critical olanlar
         return  item;

        // sayaçlar doğru çalışacak.
        // Process ederken null göndermek filtreleme yapmak demek.

        return null; // kritik olanları filtrelemiş oluyoruz.
    }
}
