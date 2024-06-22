package cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask;

import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorp;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpDataSaveExecute;
import cn.tigger.batchjob.core.datagen.common.AbstractGenDataItemWriter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class GroupTaskWriter extends AbstractGenDataItemWriter<GroupTaskDataSaveExecute, GroupTaskWrapper> {

    public GroupTaskWriter(GroupTaskDataSaveExecute execute) {
        super(execute);
    }


    @Override
    public void write(List<? extends GroupTaskWrapper> items) {
        super.writeData((List<GroupTaskWrapper>) items);
        log.info("GroupTaskWrapper write, paramsSize: {}, detailSize: {}", items.size(), items.get(0).getDetailList().size());
    }
}
