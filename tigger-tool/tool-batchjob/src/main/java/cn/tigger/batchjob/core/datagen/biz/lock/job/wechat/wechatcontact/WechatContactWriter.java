package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatContact;
import cn.tigger.batchjob.core.datagen.common.AbstractGenDataItemWriter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatContactWriter extends AbstractGenDataItemWriter<WechatContactDataSaveExecute, WechatContactWrapper> {

    public WechatContactWriter(WechatContactDataSaveExecute execute) {
        super(execute);
    }

    @Override
    public void write(List<? extends WechatContactWrapper> items) {
        super.writeData((List<WechatContactWrapper>) items);
        log.info("WechatContactWriter write, paramsSize: {}", items.size());
    }
}
