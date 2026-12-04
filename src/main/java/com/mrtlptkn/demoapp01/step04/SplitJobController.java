package com.mrtlptkn.demoapp01.step04;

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
@RequestMapping("api/splitJob")
public class SplitJobController {

    private final JobLauncher jobLauncher;
    private final Job splitJob;

    public SplitJobController(JobLauncher jobLauncher, Job splitJob){
        this.jobLauncher = jobLauncher;
        this.splitJob = splitJob;
    }


    @PostMapping
    public String run(@RequestParam("runDate") String runDate) throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {

        var params = new JobParametersBuilder()
                .addString("runDate",runDate)
                .toJobParameters();
        JobExecution execution = jobLauncher.run(splitJob,params);
        return  execution.getStatus().toString();
    }

}
