package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.label;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatContact;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactDataSaveExecute;
import cn.tigger.batchjob.core.datagen.common.AbstractGenDataItemWriter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatWorkLabelWriter extends AbstractGenDataItemWriter<WechatWorkLabelDataSaveExecute, WechatWorkLabelWrapper> {

    public WechatWorkLabelWriter(WechatWorkLabelDataSaveExecute execute) {
        super(execute);
    }

    @Override
    public void write(List<? extends WechatWorkLabelWrapper> items) {
        super.writeData((List<WechatWorkLabelWrapper>) items);
        log.info("WechatContactWriter write, paramsSize: {}", items.size());
    }
}
