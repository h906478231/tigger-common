package cn.tigger.boot.core.spring_batch.listener;

import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.boot.core.spring_batch.constant.JobConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@Slf4j
public class DataMigrationJobListener implements JobExecutionListener {

//    @Autowired
//    private MigrateProperties migrateProperties;

    @Autowired
    private JobLauncher jobLauncher;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("迁移任务开始:开始param: {},结束param: {}",
                jobExecution.getJobParameters().getString(JobConstants.START_ID),
                jobExecution.getJobParameters().getString(JobConstants.END_ID));
    }

    @Override
    public void afterJob(JobExecution jobExecution) {

        BatchStatus status = jobExecution.getStatus();
        log.info("任务执行结果: {}", status);
        // 步长+1天
        String currentEndId = jobExecution.getJobParameters().getString(JobConstants.END_ID);
        String next = LocalDate.parse(currentEndId).plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
//        JobRunContextHolder.INSTANCE.setShardingItemExecuteStartId(1, currentEndId);
//        JobRunContextHolder.INSTANCE.setShardingItemExecuteEndId(1, next);
        if ("2023-03-16".equals(next)) {
            log.info("结束调度");
            return;
        }

        String jobName = jobExecution.getJobInstance().getJobName();
        Job job = SpringUtil.getBean(jobName, Job.class);
        if (job == null) {
            log.warn("找不到job任务,放弃执行, jobName: {}", jobName);
            return;
        }
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString(JobConstants.START_ID, currentEndId)
                    .addString(JobConstants.END_ID, next)
                    .toJobParameters();
            jobLauncher.run(job, jobParameters);
        } catch (JobExecutionAlreadyRunningException e) {
            log.error("任务已经运行过了", e);
        } catch (JobRestartException e) {
            log.error("任务重启异常", e);
        } catch (JobInstanceAlreadyCompleteException e) {
            log.error("任务已经完成", e);
        } catch (JobParametersInvalidException e) {
            log.error("参数异常", e);
        }

    }
}