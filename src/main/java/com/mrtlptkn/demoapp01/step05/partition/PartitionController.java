package com.mrtlptkn.demoapp01.step05.partition;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/partition")
public class PartitionController {

    private final JobLauncher jobLauncher;
    private final Job partitionJob;
    private final Job chunkPartitionJob;

    public PartitionController(JobLauncher jobLauncher,
                               @Qualifier("partitionJob") Job partitionJob,
                               @Qualifier("chunkPartitionJob") Job chunkPartitionJob){
        this.jobLauncher = jobLauncher;
        this.partitionJob = partitionJob;
        this.chunkPartitionJob = chunkPartitionJob;
    }

    // Tasklet versiyonu
    @PostMapping
    public String run(@RequestParam("runDate") String runDate) throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {
        return launch(partitionJob, runDate);
    }

    // Chunk-oriented versiyon (PartitionChunkJobConfig)
    @PostMapping("/chunk")
    public String runChunk(@RequestParam("runDate") String runDate) throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {
        return launch(chunkPartitionJob, runDate);
    }

    private String launch(Job job, String runDate) throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {
        JobParameters params = new JobParametersBuilder().addString("runDate", runDate).toJobParameters();
        JobExecution jobExecution = jobLauncher.run(job, params);

        // run senkron çalışır. Run içindeki workerStepler paralel çalışır. run tüm paralel işlemlerin bitmesini bekler
        return jobExecution.getStatus().toString();
    }

}
