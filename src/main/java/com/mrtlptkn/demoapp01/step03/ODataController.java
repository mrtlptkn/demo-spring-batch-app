package com.mrtlptkn.demoapp01.step03;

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
@RequestMapping("api/odata")
public class ODataController {

    private final JobLauncher jobLauncher;
    private  final Job fetchProductJob;

    public ODataController(JobLauncher jobLauncher, Job fetchProductJob){
        this.jobLauncher = jobLauncher;
        this.fetchProductJob = fetchProductJob;
    }


    @PostMapping
    public String run(@RequestParam("runDate") String runDate) throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {

        var params = new JobParametersBuilder().addString("runDate",runDate).toJobParameters();
        JobExecution execution =  jobLauncher.run(fetchProductJob,params);
        return  execution.getStatus().toString();
    }

}
