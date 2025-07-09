package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser;

import cn.tigger.batchjob.autoconfigure.write.AbstractGenDataItemWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUser;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatUserWriter extends AbstractGenDataItemWriter<WechatUserDataSaveExecute, WechatUserAgg> {


    public WechatUserWriter(WechatUserDataSaveExecute execute) {
        super(execute);
    }



    @Override
    public void write(List<? extends WechatUserAgg> items) {
        super.writeData((List<WechatUserAgg>) items);
        log.info("写入托管账号, size: {}", items.size());
    }
}
