package cn.tigger.batchjob.core.dataaudit.biz.order.listen.impl;

import cn.tigger.batchjob.core.dataaudit.biz.order.JobConstants;
import cn.tigger.batchjob.core.dataaudit.biz.order.context.DataCheckContextHolder;
import cn.tigger.batchjob.core.dataaudit.biz.order.properties.DataMigrateProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.elasticjob.lite.internal.schedule.JobRegistry;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.listener.JobExecutionListenerSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author tigger
 * 2023/7/17 15:53
 **/
@Component
@Slf4j
public class CheckOrderJobExecutionListener extends JobExecutionListenerSupport {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private DataMigrateProperties migrateProperties;
    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("任务开始:开始START_ID: {}, 结束END_ID: {}",
                jobExecution.getJobParameters().getString(JobConstants.OFFSET),
                jobExecution.getJobParameters().getString(JobConstants.LIMIT)
        );
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        BatchStatus status = jobExecution.getStatus();
        log.info("任务执行结果: {}", status);
        Long offset = jobExecution.getJobParameters().getLong(JobConstants.OFFSET);
        Long nextOffset = offset + migrateProperties.getFetchSize();
        Long shardingItem = jobExecution.getJobParameters().getLong(JobConstants.SHARDING_ITEM);
        DataCheckContextHolder.INSTANCE.setShardingItemExecuteStartId(shardingItem.intValue(), offset);
        DataCheckContextHolder.INSTANCE.setShardingItemExecuteEndId(shardingItem.intValue(), nextOffset);
        JobRegistry.getInstance().getJobScheduleController("migrateUserJob").triggerJob();

    }

}
