package com.mrtlptkn.demoapp01.step01;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
@StepScope // Her bir step çağırısında buraki taklet bean üzerinden yeni bir instance ile çözümlenecek.
public class DailyPrepareTasklet implements Tasklet {

    private  static  final Logger log = LoggerFactory.getLogger(DailyPrepareTasklet.class);

    @Value("${batch.input-dir}")
    private String inputDir;

    @Value("#{jobParameters['runDate']}")
    private String runDate;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {

        Path filePath = Path.of(inputDir,"orders-" + runDate + ".csv");

        if(!Files.exists(filePath)) // Job Failed
            throw new IllegalStateException("Input File bulunamadı");
        // Dosya kontrolü vs süreçleri burada olacak
        // Eğer kodun içerisinde exception fırlatırsak step failed olur.

        // contribution değeri sayaçlar
        contribution.incrementReadCount();
        contribution.incrementWriteCount(1);
        log.info("İşlem başarılı");
        return RepeatStatus.FINISHED; // sTEP cOMPLETED
    }
}
