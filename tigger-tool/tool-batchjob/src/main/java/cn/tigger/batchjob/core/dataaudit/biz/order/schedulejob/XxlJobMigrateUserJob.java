package cn.tigger.batchjob.core.dataaudit.biz.order.schedulejob;

import cn.tigger.batchjob.autoconfigure.BatchJobScheduleContextHolder;
import cn.tigger.batchjob.autoconfigure.DataMigrateProperties;
import cn.tigger.batchjob.autoconfigure.JobConstants;
import cn.tigger.batchjob.autoconfigure.schedule.JobContext;
import cn.tigger.batchjob.autoconfigure.schedule.xxljob.XxlJobHandlerAdapter;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Optional;

@Component(value = JobHandlerConstant.ORDER_DATA_AUDIT_HANDLER)
@Slf4j
public class XxlJobMigrateUserJob extends XxlJobHandlerAdapter {

    @Resource
    @Qualifier("checkOrderJob")
    private Job checkOrderJob;

    @Resource
    private JobLauncher jobLauncher;

    @Autowired
    private DataMigrateProperties migrateProperties;

    @Override
    public void doJob(JobContext context) {
        log.debug("收到job参数: {}", context);
        //当前分片
        int shardingItem = context.getShardingItem();
        String shardingParameter = context.getShardingParameter();
        Iterable<String> params = Splitter.on(",").split(shardingParameter);

        // 获取当前分片实例处理的数据范围 (taskStartId, taskEndId]
        Long taskStartId = Long.valueOf(Iterables.get(Splitter.on("@").split(Iterables.get(params, shardingItem)), 0).split("=")[1]);
        Long taskEndId = Long.valueOf(Iterables.get(Splitter.on("@").split(Iterables.get(params, shardingItem)), 1));

        // 查看当前分片处理的上下文数据
        Optional<Long> currentStartId = BatchJobScheduleContextHolder.INSTANCE.getShardingItemExecuteStartId(shardingItem);
        Optional<Long> currentEndId = BatchJobScheduleContextHolder.INSTANCE.getShardingItemExecuteEndId(shardingItem);

        Long executeStartId, executeEndId, executeOffset, executeLimit;
        // 不存在则是第一次执行
        if (!currentStartId.isPresent() && !currentEndId.isPresent()) {
            log.debug("第一次执行");
            executeStartId = taskStartId;
            executeEndId = taskStartId + migrateProperties.getUserMigrateStep();

            // 记录当前上下文
            BatchJobScheduleContextHolder.INSTANCE.setShardingItemExecuteStartId(shardingItem, taskStartId);
            BatchJobScheduleContextHolder.INSTANCE.setShardingItemExecuteEndId(shardingItem, executeEndId);

            // 分页设置
            executeOffset = taskStartId;
            executeLimit = checkAndReturnExecuteLimit(executeOffset, taskEndId);
        } else {
            executeStartId = currentStartId.get();
            executeEndId = currentEndId.get();

            // 分页设置
            executeOffset = executeStartId;
            executeLimit = checkAndReturnExecuteLimit(executeOffset, taskEndId);
            if (executeOffset >= taskEndId) {
                log.info("当前要执行的offset: {},大于或等于任务最大执行数据范围: {}, 任务不再执行", executeOffset, taskEndId);
                return;
            }
        }
        log.info("执行参数，shardingItem: {}, startId: {}, endId: {}, executeOffset: {}, executeLimit: {}", shardingItem, executeStartId, executeEndId, executeOffset, executeLimit);
        // 调度执行
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong(JobConstants.BEGIN_ID, executeStartId)
                .addLong(JobConstants.END_ID, executeEndId)
                .addLong(JobConstants.OFFSET, executeOffset)
                .addLong(JobConstants.LIMIT, executeLimit)
                .addLong(JobConstants.SHARDING_ITEM, (long) shardingItem)
                .toJobParameters();
        try {
            jobLauncher.run(checkOrderJob, jobParameters);
        } catch (JobExecutionAlreadyRunningException e) {
            log.error("任务已经运行过了", e);
        } catch (JobRestartException e) {
            log.error("任务重启异常", e);
        } catch (JobInstanceAlreadyCompleteException e) {
            log.error("任务已经完成", e);
        } catch (JobParametersInvalidException e) {
            log.error("参数异常", e);
        } catch (Exception e) {
            log.error("未知异常", e);
        }
    }

    /**
     * 校验分页大小
     * @param executeOffset 当前执行的分页offset
     * @param taskEndId 任务数据endId
     * @return limit
     */
    private Long checkAndReturnExecuteLimit(Long executeOffset, Long taskEndId) {
        Long stepSize = Long.valueOf(migrateProperties.getUserMigrateStep());
        if (executeOffset + stepSize > taskEndId) {
            return taskEndId - executeOffset;
        }
        return Long.valueOf(migrateProperties.getUserMigrateStep());
    }

    @Override
    public String getJobName() {
        return JobHandlerConstant.ORDER_DATA_AUDIT_HANDLER;
    }

}

