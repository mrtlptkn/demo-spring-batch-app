package com.mrtlptkn.demoapp01.step05.partition;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/partition")
public class PartitionController {

    private final JobLauncher jobLauncher;
    private final Job partitionJob;

    public PartitionController(JobLauncher jobLauncher, Job partitionJob){
        this.jobLauncher = jobLauncher;
        this.partitionJob = partitionJob;
    }

    @PostMapping
    public String run(@RequestParam("runDate") String runDate) throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {
        var params = new JobParametersBuilder().addString("runDate",runDate).toJobParameters();
        JobExecution jobExecution =  jobLauncher.run(partitionJob,params);

        // run senkron çalışır. Run içindeki workerStepler paralel çalışır. run tüm paralel işlemlerin bitmesini bekler
        return  jobExecution.getStatus().toString();
    }

}
