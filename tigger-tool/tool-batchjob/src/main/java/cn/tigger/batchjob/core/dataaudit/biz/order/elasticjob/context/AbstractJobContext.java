package cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.context;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * a
 *
 * @author tigger
 * 2024/4/17 1:43
 **/

@SuperBuilder
@Data
public abstract class AbstractJobContext implements JobContext {
    private String jobName;
    private String taskId;
    private String jobParameter;
}
