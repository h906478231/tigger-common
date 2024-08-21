package cn.tigger.batchjob.core.dataaudit.biz.order.schedulejob;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * 任务上下文
 *
 * @author tigger
 * 2024/4/12 11:06
 **/
@Builder
@Data
@AllArgsConstructor
public class JobContext {
    /**
     * 任务id
     */
    private final String taskId;
    /**
     * job任务名曾
     */
    private final String jobName;
    /**
     * 分片总数
     */
    private final int shardingTotalCount;
    /**
     * 任务参数
     */
    private final String jobParameter;
    /**
     * 当前分片实例下标
     */
    private final int shardingItem;
    /**
     * 分片任务参数
     */
    private final String shardingParameter;
}
