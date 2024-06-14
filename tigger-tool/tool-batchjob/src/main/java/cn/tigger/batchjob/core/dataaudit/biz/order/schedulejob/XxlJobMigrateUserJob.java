package cn.tigger.batchjob.core.dataaudit.biz.order.schedulejob;

import cn.tigger.batchjob.core.dataaudit.biz.order.JobConstants;
import cn.tigger.batchjob.core.dataaudit.biz.order.context.DataCheckContextHolder;
import cn.tigger.batchjob.core.dataaudit.biz.order.properties.DataMigrateProperties;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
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
public class XxlJobMigrateUserJob extends AbstractTaskHandler {

    @Resource
    @Qualifier("checkOrderJob")
    private Job checkOrderJob;

    @Resource
    private JobLauncher jobLauncher;
    @Resource
    private JobOperator jobOperator;

    @Autowired
    private DataMigrateProperties migrateProperties;


    @Override
    public void handle(JobContext context) {
        log.info("收到job参数: {}", context);
        //当前分片
        int shardingItem = context.getShardingItem();
        String shardingParameter = context.getShardingParameter();
        Iterable<String> params = Splitter.on(",").split(shardingParameter);

        Long taskStartId = Long.valueOf(Iterables.get(Splitter.on("@").split(Iterables.get(params, shardingItem)), 0).split("=")[1]);
        Long taskEndId = Long.valueOf(Iterables.get(Splitter.on("@").split(Iterables.get(params, shardingItem)), 1));

        Optional<Long> currentStartId = DataCheckContextHolder.INSTANCE.getShardingItemExecuteStartId(
                shardingItem);
        Optional<Long> currentEndId = DataCheckContextHolder.INSTANCE.getShardingItemExecuteEndId(
                shardingItem);

        Long executeStartId;
        Long executeEndId;
        Long executeOffset;
        Long executeLimit;
        if (!currentStartId.isPresent()) {
            log.info("第一次执行");
            executeStartId = taskStartId;
            executeEndId = taskStartId + migrateProperties.getUserMigrateStep();
            DataCheckContextHolder.INSTANCE.setShardingItemExecuteStartId(shardingItem, taskStartId);
            DataCheckContextHolder.INSTANCE.setShardingItemExecuteEndId(shardingItem, executeEndId);
            // 分页设置
            executeOffset = taskStartId;
            executeLimit = Long.valueOf(migrateProperties.getUserMigrateStep());
            DataCheckContextHolder.INSTANCE.setShardingItemExecuteOffset(shardingItem, executeOffset);
            DataCheckContextHolder.INSTANCE.setShardingItemExecuteLimit(shardingItem, executeLimit);
            log.info("设置上下文成功，startId:{},endId:{}, executeOffset: {}, executeLimit: {}", executeStartId, executeEndId, executeOffset, executeLimit);
        } else {
            log.info("非第一次执行");
//            if (NumberUtil.isGreater(new BigDecimal(currentEndId.get()), new BigDecimal(taskEndId))) {
//                log.info("当前要执行的id:{},大于了任务最大执行id:{},任务不再执行", currentEndId.get(), taskEndId);
//                return;
//            }
            executeStartId = DataCheckContextHolder.INSTANCE.getShardingItemExecuteStartId(shardingItem).get();
            executeEndId = DataCheckContextHolder.INSTANCE.getShardingItemExecuteEndId(shardingItem).get();

            // 分页设置
            executeOffset = executeEndId;
            executeLimit = Long.valueOf(migrateProperties.getUserMigrateStep());
            if(executeOffset > taskEndId){
                log.info("当前要执行的id:{},大于了任务最大执行id:{},任务不再执行", executeOffset, taskEndId);
                return;
            }
            DataCheckContextHolder.INSTANCE.setShardingItemExecuteOffset(shardingItem, executeOffset);

        }
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong(JobConstants.BEGIN_ID, executeStartId)
                .addLong(JobConstants.END_ID, executeEndId)
                .addLong(JobConstants.OFFSET, executeOffset)
                .addLong(JobConstants.LIMIT, executeLimit)
                .addLong(JobConstants.SHARDING_ITEM, Long.valueOf(shardingItem))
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
        }
    }

    @Override
    public String getJobName() {
        return JobHandlerConstant.ORDER_DATA_AUDIT_HANDLER;
    }
}

