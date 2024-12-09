package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.listener.JobExecutionListenerSupport;

import java.util.concurrent.Executors;

/**
 * @author tigger
 * 2023/7/17 15:53
 **/
@Slf4j
public class ContactRedisMessageTransferJobExecutionListener extends JobExecutionListenerSupport {

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("{}任务开始: messageKey: {}",
                jobExecution.getJobInstance().getJobName(), jobExecution.getJobParameters().getString(LockJobConstant.MESSAGE_KEY)
        );
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        BatchStatus status = jobExecution.getStatus();
        log.debug("{}任务执行结果: {}", jobExecution.getJobInstance().getJobName(), status);
        // 驱动下一次任务开始
        if (ContactRedisKeyContextHolder.isEmpty()) {
            log.info("{}任务执行结束", jobExecution.getJobInstance().getJobName());
            return;
        }
        String messageKey = ContactRedisKeyContextHolder.getAndRemove();
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                JobParameters jobParameters = new JobParametersBuilder()
                        .addString(LockJobConstant.MESSAGE_KEY, messageKey)
                        .toJobParameters();
                SpringUtil.getBean("jobLauncher", JobLauncher.class).run(SpringUtil.getBean("redisMessageTransferJob", Job.class), jobParameters);
            } catch (Exception e) {
                log.error("{}任务执行失败, e: {}", jobExecution.getJobInstance().getJobName(), ExceptionUtils.getStackTrace(e));
            }
        });


    }

}
