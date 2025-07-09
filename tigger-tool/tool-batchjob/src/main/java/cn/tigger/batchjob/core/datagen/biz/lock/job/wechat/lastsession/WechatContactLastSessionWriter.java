package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.lastsession;

import cn.tigger.batchjob.autoconfigure.write.AbstractGenDataItemWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactDataSaveExecute;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatContactLastSessionWriter extends AbstractGenDataItemWriter<WechatContactLastSessionDataSaveExecute, WechatContactLastSessionWrapper> {

    public WechatContactLastSessionWriter(WechatContactLastSessionDataSaveExecute execute) {
        super(execute);
    }

    @Override
    public void write(List<? extends WechatContactLastSessionWrapper> items) {
        super.writeData((List<WechatContactLastSessionWrapper>) items);
        log.info("写入托管账号联系人最近会话, size: {}, uin: {}", items.size(), items.get(0).getUserIndex());
    }
}
