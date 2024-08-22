package cn.tigger.batchjob.core.dataaudit.biz.order.schedulejob.adapter;


import cn.tigger.batchjob.core.dataaudit.biz.order.schedulejob.IJobHandler;
import cn.tigger.batchjob.core.dataaudit.biz.order.schedulejob.JobContext;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.executor.XxlJobExecutor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * Xxl处理器适配器
 * @author tigger
 * 2024/7/18 16:05
 **/
@Component
@Slf4j
public abstract class XxlJobHandlerAdapter extends com.xxl.job.core.handler.IJobHandler implements IJobHandler, InitializingBean {
    @Override
    public void execute() throws Exception {
        log.info("【{}】=======================定时任务开始执行=======================", getJobName());
        try {
            doJob(JobContext.builder()
                    .taskId(String.valueOf(XxlJobHelper.getJobId()))
                    .jobName(getJobName())
                    .shardingParameter(XxlJobHelper.getJobParam())
                    .jobParameter(XxlJobHelper.getJobParam())
                    .shardingItem(XxlJobHelper.getShardIndex())
                    .shardingTotalCount(XxlJobHelper.getShardTotal())
                    .build());
        } catch (Exception e) {
            log.error("【{}】任务执行异常, e: {}", getJobName(), ExceptionUtils.getStackTrace(e));
        }
    }


    /**
     * 把当前的任务执行处理器注册到XXL Job
     *
     * @throws Exception
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        // 把当前类注册成JobHandler
        XxlJobExecutor.registJobHandler(getJobName(), this);
    }

}
