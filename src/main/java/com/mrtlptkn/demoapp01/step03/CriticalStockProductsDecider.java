package com.mrtlptkn.demoapp01.step03;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// HIGH_CRITICAL_STOCK girerse Alert Step çalışsın
// NORMAL olursa reportStep çalışsın.

@Component
public class CriticalStockProductsDecider implements JobExecutionDecider {

    @Value("${batch.critical-stock-threshold}")
    private Integer criticalStockThreshold;

    @Override
    public FlowExecutionStatus decide(JobExecution jobExecution, StepExecution stepExecution) {

        // karar verme akışımızın algoritmasını buraya yazarız
        // Burada harici bir service ile akış kontrollerini yönetebiliriz.
        // Job seviyesinde steplerin hangi akış ile ilerleyeceğine karar vermemizi sağlayan bir servis yapısı.

        if(jobExecution.getStepExecutions().stream().anyMatch(se -> se.getStepName().equals("fetchProductStep") && se.getFilterCount() > criticalStockThreshold)) {
            return new FlowExecutionStatus("HIGH_CRITICAL_STOCK");
        }

        return new FlowExecutionStatus("NORMAL");
    }
}
