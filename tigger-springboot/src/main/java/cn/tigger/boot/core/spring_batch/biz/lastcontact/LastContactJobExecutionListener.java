package cn.tigger.boot.core.spring_batch.biz.lastcontact;

import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.boot.core.spring_batch.constant.JobConstants;
import cn.tigger.boot.core.spring_batch.executionListener.ExecutionListenerSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;

/**
 * @author tigger
 * 2023/7/17 15:53
 **/
@Component
@Slf4j
public class LastContactJobExecutionListener extends ExecutionListenerSupport {

    @Autowired
    private JobLauncher jobLauncher;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("lastContactJob迁移任务开始:开始START_ID: {}, 结束END_ID: {}",
                jobExecution.getJobParameters().getString(JobConstants.START_ID),
                jobExecution.getJobParameters().getString(JobConstants.END_ID)
        );
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        BatchStatus status = jobExecution.getStatus();
        log.info("lastContactJob任务执行结果: {}", status);




        String currentStartId = jobExecution.getJobParameters().getString(JobConstants.START_ID);
        String currentEndId = jobExecution.getJobParameters().getString(JobConstants.END_ID);
        if (currentStartId == null || currentEndId == null || Long.parseLong(currentStartId) >= 2884316) {
            log.info("结束调度");
            return;
        }

        String nextEndId = String.valueOf(Long.parseLong(currentEndId) + (Long.parseLong(currentEndId) - Long.parseLong(currentStartId)));


        String jobName = jobExecution.getJobInstance().getJobName();
        Job job = SpringUtil.getBean(jobName, Job.class);
        if (job == null) {
            log.warn("找不到job任务,放弃执行, jobName: {}", jobName);
            return;
        }
        JobParameters jobParameters = new JobParametersBuilder()
                .addString(JobConstants.START_ID, currentEndId)
                .addString(JobConstants.END_ID, nextEndId)
                .toJobParameters();

        Executors.newSingleThreadExecutor().submit(() -> doRun(job, jobParameters))
        ;
    }

    @Override
    public boolean support(JobExecution jobExecution) {
        // 单次步长500主键id (0,500] (500,1000]

        String currentStartId = jobExecution.getJobParameters().getString(JobConstants.START_ID);
        String currentEndId = jobExecution.getJobParameters().getString(JobConstants.END_ID);
        if (currentStartId == null || currentEndId == null || Long.parseLong(currentStartId) >= 21992) {
            log.info("结束调度");
            return false;
        }
        return true;
    }

    @Override
    public String getJobName() {
        return "lastContactJob";
    }
}
