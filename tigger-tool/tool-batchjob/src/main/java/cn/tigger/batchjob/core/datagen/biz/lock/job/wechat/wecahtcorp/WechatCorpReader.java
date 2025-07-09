package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp;

import cn.tigger.batchjob.autoconfigure.reader.GenDataItemReader;
import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatCorpReader implements GenDataItemReader<WechatCorp, LockContext> {

    private final AtomicInteger incr = new AtomicInteger(1);

    private final LockContext context;

    public WechatCorpReader(LockContext context) {
        this.context = context;
    }


    @Override
    public boolean isExist(LockContext context) {
        // 结束
        return context.getCorpSize() < incr.get();
    }


    @Override
    public WechatCorp read() {
        context.passCheck(true);
        if (isExist(context)) {
            return null;
        }
        int currId = incr.getAndIncrement();
        WechatCorp model = new WechatCorp();
        model.setCorpId(getCorpId(currId));
        model.setCorpName(getCorpName(currId));
        model.setCorpFullName(getCorpFullName(currId));
        log.info("WechatCorp read, data: {}", model);
        return model;
    }

    private String getCorpFullName(int currId) {
        return "企业全名" + currId;
    }

    private String getCorpName(int currId) {
        return "企业" + currId;
    }

    public static String getCorpId(int currId) {
//        return "corp_" + currId;
        return String.valueOf(currId);
    }


}
