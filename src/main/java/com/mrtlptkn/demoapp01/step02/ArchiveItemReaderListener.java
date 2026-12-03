package com.mrtlptkn.demoapp01.step02;

import org.springframework.batch.core.ItemReadListener;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.stereotype.Component;

@Component
@StepScope
public class ArchiveItemReaderListener implements ItemReadListener<Order> {

    @Override
    public void afterRead(Order item) {
        ItemReadListener.super.afterRead(item);
    }

    @Override
    public void onReadError(Exception ex) {
        ItemReadListener.super.onReadError(ex);
    }
}
