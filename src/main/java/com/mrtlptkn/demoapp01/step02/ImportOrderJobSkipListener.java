package com.mrtlptkn.demoapp01.step02;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.stereotype.Component;

@Component
@StepScope
public class ImportOrderJobSkipListener implements SkipListener<RawOrder,Order> {

    private final static Logger logger = LoggerFactory.getLogger(ImportOrderJobSkipListener.class);

    @Override
    public void onSkipInRead(Throwable t) {
        logger.info("{} okuma hatası", t.getMessage());
        SkipListener.super.onSkipInRead(t);
    }

    @Override
    public void onSkipInProcess(RawOrder item, Throwable t) {
        logger.info("{} process hatası, hata mesajı {}", item.order_id(), t.getMessage());
        SkipListener.super.onSkipInProcess(item, t);
    }


    @Override
    public void onSkipInWrite(Order item, Throwable t) {
        logger.info("{} işlenemedyen kayıt, hata mesajı {}", item.order_id(), t.getMessage());
        SkipListener.super.onSkipInWrite(item, t);
    }
}
