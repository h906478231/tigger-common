package cn.tigger.batchjob.autoconfigure.schedule;


/**
 * 任务处理接口
 * @author tigger
 * 2024/7/18 16:07
 **/
public interface IJobHandler {

    /**
     * 任务执行
     * @param context 上下文处理
     * @throws Exception
     */
    void doJob(JobContext context) throws Exception;


    /**
     * 返回该定时任务执行器的名称
     *
     * @return 定时器的BEAN NAME 用于注册到xxl job ,
     * 对应的 处理器实现后请把这个BEAN NAME 写在 [任务常量类] 中
     */
    String getJobName();
}
