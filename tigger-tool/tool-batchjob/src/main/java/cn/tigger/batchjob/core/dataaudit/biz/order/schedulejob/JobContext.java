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
    private final String jobName;
    private final String taskId;
    private final int shardingTotalCount;
    private final String jobParameter;
    private final int shardingItem;
    private final String shardingParameter;
}
