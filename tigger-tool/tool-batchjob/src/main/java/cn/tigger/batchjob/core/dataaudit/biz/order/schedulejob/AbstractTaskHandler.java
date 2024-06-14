package cn.tigger.batchjob.core.dataaudit.biz.order.schedulejob;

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
 * @author : silver_chariot
 * @date : 2022/11/15 14:10
 **/

@Component
@Slf4j
public abstract class AbstractTaskHandler extends IJobHandler implements InitializingBean {
    /**
     * 打印 slf4j 和xxlJob的INFO 日志
     *
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    public static void info(String format, Object... arguments) {
        log.info(format, arguments);
        XxlJobHelper.log(format, arguments);
    }

    /**
     * 打印 slf4j 和xxlJob的ERROR 日志
     *
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    public static void error(String format, Object... arguments) {
        log.error(format, arguments);
        XxlJobHelper.log(format, arguments);
    }

    @Override
    public void execute() {
        XxlJobHelper.log("【{}】=======================定时任务开始执行=======================", getJobName());
        try {
            handle(JobContext.builder()
                    .taskId(String.valueOf(XxlJobHelper.getJobId()))
                    .jobName(getJobName())
                    .shardingParameter(XxlJobHelper.getJobParam())
                    .jobParameter(XxlJobHelper.getJobParam())
                    .shardingItem(XxlJobHelper.getShardIndex())
                    .shardingTotalCount(XxlJobHelper.getShardTotal())
                    .build());
        } catch (Exception e) {
            error("【{}】任务执行异常, e: {}", getJobName(), ExceptionUtils.getStackTrace(e));
        }
    }

    /**
     * job处理
     *
     * @param context 上下文
     */
    public abstract void handle(JobContext context);

    /**
     * 返回该定时任务执行器的名称
     *
     * @return 定时器的BEAN NAME 用于注册到xxl job ,
     * 对应的 处理器实现后请把这个BEAN NAME 写在{@link JobHandlerConstant } 中
     */
    public abstract String getJobName();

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
