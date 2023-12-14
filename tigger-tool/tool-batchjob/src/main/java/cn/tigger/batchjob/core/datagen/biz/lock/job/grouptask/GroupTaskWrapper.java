package cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.GroupMessageTask;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.GroupMessageTaskDetail;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.GroupMessageTaskUinRef;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/12/13 11:24
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupTaskWrapper {
    private GroupMessageTask task;
    private List<GroupMessageTaskDetail> detailList;
    private List<GroupMessageTaskUinRef> uinRefList;


}
