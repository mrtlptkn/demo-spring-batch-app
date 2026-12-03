package com.mrtlptkn.demoapp01.step02;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.stereotype.Component;

@Component
@JobScope
public class ImportJobListener implements JobExecutionListener {

    private static final Logger logger = LoggerFactory.getLogger(ImportJobListener.class);


    @Override
    public void beforeJob(JobExecution jobExecution) {
        logger.info("Job  Start Date {} Is Running {} JobId", jobExecution.getStartTime(),jobExecution.isRunning(), jobExecution.getJobId());

        JobExecutionListener.super.beforeJob(jobExecution);
    }

    @Override
    public void afterJob(JobExecution jobExecution) {

        logger.info("Job Status {}, Step State", jobExecution.getStatus());

        jobExecution.getStepExecutions().stream().forEach(item -> {
            logger.info("Job Step Name {}, Step Status", item.getStepName(), item.getStatus());
        });

        JobExecutionListener.super.afterJob(jobExecution);
    }

}
