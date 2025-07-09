package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.message;

import cn.tigger.batchjob.autoconfigure.write.AbstractGenDataItemWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.lastsession.WechatContactLastSessionDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.lastsession.WechatContactLastSessionWrapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatContactMessageWriter extends AbstractGenDataItemWriter<WechatContactMessageDataSaveExecute, WechatContactMessageWrapper> {

    public WechatContactMessageWriter(WechatContactMessageDataSaveExecute execute) {
        super(execute);
    }

    @Override
    public void write(List<? extends WechatContactMessageWrapper> items) {
        super.writeData((List<WechatContactMessageWrapper>) items);
        log.info("写入托管账号联系人消息, size: {}", items.size());
    }
}
