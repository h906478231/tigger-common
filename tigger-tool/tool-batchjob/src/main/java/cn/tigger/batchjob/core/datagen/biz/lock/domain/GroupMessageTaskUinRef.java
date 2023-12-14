package cn.tigger.batchjob.core.datagen.biz.lock.domain;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 群发任务与企微号关系表(GroupMessageTaskUinRef)表实体类
 *
 * @author tigger
 * @since 2023-11-30 14:12:50
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupMessageTaskUinRef {
    /**
     * 任务ID
     */
    private Long taskId;
    /**
     * 关联uin
     */
    private String uin;

}

