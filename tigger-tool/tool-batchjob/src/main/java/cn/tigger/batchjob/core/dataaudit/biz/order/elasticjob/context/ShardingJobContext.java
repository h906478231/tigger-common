package cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.context;

import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * 任务上下文
 *
 * @author tigger
 * 2024/4/12 11:06
 **/
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@Data
public class ShardingJobContext extends AbstractJobContext {

    private int shardingTotalCount;
    private int shardingItem;
    private String shardingParameter;

}
