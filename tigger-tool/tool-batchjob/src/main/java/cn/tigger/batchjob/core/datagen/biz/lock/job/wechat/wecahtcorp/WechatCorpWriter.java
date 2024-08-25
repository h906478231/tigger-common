package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp;

import cn.tigger.batchjob.autoconfigure.gendata.AbstractGenDataItemWriter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatCorpWriter extends AbstractGenDataItemWriter<WechatCorpDataSaveExecute, WechatCorp> {

    public WechatCorpWriter(WechatCorpDataSaveExecute execute) {
        super(execute);
    }


    @Override
    public void write(List<? extends WechatCorp> items) {
        super.writeData((List<WechatCorp>) items);
        log.info("WechatCorpWriter write, paramsSize: {}", items.size());
    }
}
