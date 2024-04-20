package cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.handler;

import cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.context.ShardingJobContext;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.executor.XxlJobExecutor;
import com.xxl.job.core.handler.IJobHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * 类名: 网点任务装饰者
 *
 * @author : tigger
 * @date : 2022/11/15 14:10
 **/

@Component
@Slf4j
public abstract class XxlJobShardingTaskHandlerSupport extends IJobHandler implements TaskHandler<ShardingJobContext>, LogSupport, InitializingBean {
    /**
     * 打印 slf4j 和xxlJob的INFO 日志
     *
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    public void info(String format, Object... arguments) {
        log.info(format, arguments);
        XxlJobHelper.log(format, arguments);
    }

    /**
     * 打印 slf4j 和xxlJob的ERROR 日志
     *
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    public void error(String format, Object... arguments) {
        log.error(format, arguments);
        XxlJobHelper.log(format, arguments);
    }

    @Override
    public void execute() {
        XxlJobHelper.log("【{}】=======================XxlJob定时任务开始执行=======================", getJobName());
        try {
            handle(ShardingJobContext.builder()
                    .taskId(String.valueOf(XxlJobHelper.getJobId()))
                    .jobName(getJobName())
                    .jobParameter(XxlJobHelper.getJobParam())
                    .shardingTotalCount(XxlJobHelper.getShardTotal())
                    .shardingItem(XxlJobHelper.getShardIndex())
                    .shardingParameter(XxlJobHelper.getJobParam())
                    .build());
        } catch (Exception e) {
            error("【{}】任务执行异常, e: {}", getJobName(), ExceptionUtils.getStackTrace(e));
        }
    }


    /**
     * 把当前的任务执行处理器注册到XXL Job
     */
    @Override
    public void afterPropertiesSet() {
        // 把当前类注册成JobHandler
        XxlJobExecutor.registJobHandler(getJobName(), this);
    }
}
