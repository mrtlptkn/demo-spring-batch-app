package com.mrtlptkn.demoapp01.step02;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.function.EntityResponse;


// localhost:8080/api/importJob?runDate=2026-12-02

@RestController
@RequestMapping("api/importJob")
public class ImportJobController {

    private final JobLauncher jobLauncher;
    private final Job importOrderJob;

    public ImportJobController(JobLauncher jobLauncher, Job importOrderJob){
        this.jobLauncher = jobLauncher;
        this.importOrderJob = importOrderJob;
    }

    @PostMapping
    public ResponseEntity<JobExecution> run(@RequestParam("runDate") String runDate) throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {

        var params = new JobParametersBuilder().addString("runDate",runDate).toJobParameters();
        JobExecution execution =  jobLauncher.run(importOrderJob,params);

        return new ResponseEntity<>(execution, HttpStatus.CREATED);
    }

}
