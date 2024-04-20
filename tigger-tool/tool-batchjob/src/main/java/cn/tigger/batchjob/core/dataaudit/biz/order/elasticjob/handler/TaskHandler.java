package cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.handler;

import cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.JobHandlerConstant;
import cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.context.JobContext;

/**
 * 任务处理接口
 */
public interface TaskHandler<C extends JobContext> {

    void handle(C context);

    /**
     * 返回该定时任务执行器的名称
     *
     * @return 定时器的BEAN NAME 用于注册到xxl job ,
     * 对应的 处理器实现后请把这个BEAN NAME 写在{@link JobHandlerConstant } 中
     */
    String getJobName();
}
