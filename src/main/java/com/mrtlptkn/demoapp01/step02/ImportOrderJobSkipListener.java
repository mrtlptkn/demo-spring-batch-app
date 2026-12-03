package com.mrtlptkn.demoapp01.step02;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.file.FlatFileParseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Component
@StepScope
public class ImportOrderJobSkipListener implements SkipListener<RawOrder,Order> {

    private final static Logger logger = LoggerFactory.getLogger(ImportOrderJobSkipListener.class);

    @Value("${batch.output-dir}")
    private String outputDir;

    @Value("#{jobParameters['runDate']}")
    private String runDate;

    private static  final  String FILE_HEADER = "raw_data,reason";


    @Override
    public void onSkipInRead(Throwable t) {
        try {
            logger.info("{} okuma hatası", t.getMessage());
            String rawData = (t instanceof FlatFileParseException ex ? ex.getMessage(): t.getMessage());
            write(rawData,t.getMessage());
            SkipListener.super.onSkipInRead(t);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onSkipInProcess(RawOrder item, Throwable t) {

        try {
            logger.info("{} process hatası, hata mesajı {}", item.order_id(), t.getMessage());
            write(item.toCsv(), t.getMessage());
            SkipListener.super.onSkipInProcess(item, t);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


    @Override
    public void onSkipInWrite(Order item, Throwable t) {
        try {
            logger.info("{} işlenemedyen kayıt, hata mesajı {}", item.order_id(), t.getMessage());
            SkipListener.super.onSkipInWrite(item, t);
            write(item.toCsv(),t.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void write(String rawData,String reason) throws IOException {
        Path file = Path.of(outputDir,"skipped-orders-" + runDate + ".csv");
        Files.createDirectories(file.getParent());

        // Dosya yoksa csv ilk başlık satırını aç
        if(!Files.exists(file)){
            Files.writeString(file,FILE_HEADER + System.lineSeparator());
        }

        String line = rawData + "," + reason + System.lineSeparator();
        Files.writeString(file,line, StandardOpenOption.APPEND); // her gelen kaydı üstüne ekleyerek yazdır.

    }
}
