package cn.tigger.boot.core.spring_batch.executionListener;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 执行器监听支持
 *
 * @author tigger
 * 2023/7/17 18:53
 **/
@Slf4j
public abstract class ExecutionListenerSupport implements JobExecutionListener {

    @Autowired
    private JobLauncher jobLauncher;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        throw new UnsupportedOperationException();
    }

    public void doRun(Job job, JobParameters jobParameters) {
        try {
            jobLauncher.run(job, jobParameters);
        } catch (JobExecutionAlreadyRunningException e) {
            log.error("任务 {} 已经运行过了, 异常: {}", getJobName(), ExceptionUtils.getStackTrace(e));
        } catch (JobRestartException e) {
            log.error("任务 {} 重启异常, 异常: {}", getJobName(), ExceptionUtils.getStackTrace(e));
        } catch (JobInstanceAlreadyCompleteException e) {
            log.error("任务 {} 已经完成, 异常: {}", getJobName(), ExceptionUtils.getStackTrace(e));
        } catch (JobParametersInvalidException e) {
            log.error("任务 {} 参数异常, 异常: {}", getJobName(), ExceptionUtils.getStackTrace(e));
        }
    }


    public abstract boolean support(JobExecution jobExecution);


    public abstract String getJobName();

}
