package com.mrtlptkn.demoapp01.step01;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

// mvn spring-boot:run -Dspring-boot.run.arguments="--batch.run=daily-prepare-step"
// Controller yazmadan yada schedular yazmadan komut satırında çalıştırmak için


@Component
@ConditionalOnProperty(name="batch.run",havingValue = "daily-prepare-step")
public class DailyPrepareCommandLineRunner implements CommandLineRunner {

    private final JobLauncher jobLauncher;
//    @Qualifier("job1")
    private final Job prepareDailyJob;

    public DailyPrepareCommandLineRunner(JobLauncher jobLauncher,Job prepareDailyJob){
        this.jobLauncher = jobLauncher;
        this.prepareDailyJob = prepareDailyJob;
    }

    @Override
    public void run(String... args) throws Exception {

        JobParameters param =  new JobParametersBuilder()
                .addString("runDate", LocalDate.now()
                        .toString())
                .toJobParameters();

        JobExecution jobExecution =  jobLauncher.run(prepareDailyJob,param);
    }
}
