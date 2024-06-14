package cn.tigger.batchjob.core.dataaudit.biz.order.listen.impl;

import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.batchjob.core.dataaudit.biz.order.JobConstants;
import cn.tigger.batchjob.core.dataaudit.biz.order.context.DataCheckContextHolder;
import cn.tigger.batchjob.core.dataaudit.biz.order.schedulejob.JobHandlerConstant;
import cn.tigger.batchjob.core.dataaudit.biz.order.properties.DataMigrateProperties;
import com.xxl.job.core.executor.XxlJobExecutor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListenerSupport;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;

/**
 * @author tigger
 * 2023/7/17 15:53
 **/
@Component
@Slf4j
public class CheckOrderJobExecutionListener extends JobExecutionListenerSupport {


    // 注册失败
    //    @Autowired
    //    private DataMigrateProperties migrateProperties;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("任务开始:开始START_ID: {}, 结束END_ID: {}",
                jobExecution.getJobParameters().getString(JobConstants.BEGIN_ID),
                jobExecution.getJobParameters().getString(JobConstants.END_ID)
        );
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        BatchStatus status = jobExecution.getStatus();
        log.info("任务执行结果: {}", status);
        // 驱动下一次任务开始
        Long currentEndId = jobExecution.getJobParameters().getLong(JobConstants.END_ID);
        Long next = currentEndId + SpringUtil.getBean(DataMigrateProperties.class).getUserMigrateStep();
        Long shardingItem = jobExecution.getJobParameters().getLong(JobConstants.SHARDING_ITEM);
        DataCheckContextHolder.INSTANCE.setShardingItemExecuteStartId(shardingItem.intValue(), currentEndId);
        DataCheckContextHolder.INSTANCE.setShardingItemExecuteEndId(shardingItem.intValue(), next);
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                XxlJobExecutor.loadJobHandler(JobHandlerConstant.ORDER_DATA_AUDIT_HANDLER).execute();
        //        JobRegistry.getInstance().getJobScheduleController("migrateUserJob").triggerJob();
            } catch (Exception e) {
                log.info("任务执行失败, e: {}", ExceptionUtils.getStackTrace(e));
            }
        });


    }

}
