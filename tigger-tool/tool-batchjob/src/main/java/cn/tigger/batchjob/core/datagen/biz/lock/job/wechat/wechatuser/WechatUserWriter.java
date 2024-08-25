package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser;

import cn.tigger.batchjob.autoconfigure.gendata.AbstractGenDataItemWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatUser;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatUserWriter extends AbstractGenDataItemWriter<WechatUserDataSaveExecute, WechatUser> {


    public WechatUserWriter(WechatUserDataSaveExecute execute) {
        super(execute);
    }

    @Override
    public void write(List<? extends WechatUser> items) {
        super.writeData((List<WechatUser>) items);
        log.info("WechatUserWriter write, paramsSize: {}", items.size());
    }

}
