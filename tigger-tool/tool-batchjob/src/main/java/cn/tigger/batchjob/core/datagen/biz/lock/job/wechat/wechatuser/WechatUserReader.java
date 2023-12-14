package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser;

import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatUser;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpReader;
import cn.tigger.batchjob.core.datagen.common.GenDataItemReader;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatUserReader implements GenDataItemReader<WechatUser> {

    private AtomicInteger prmaryIdIncr = new AtomicInteger(1);
    private AtomicInteger corpIncr = new AtomicInteger(1);
    private AtomicInteger userIncr = new AtomicInteger(1);

    private final LockContext context;

    public WechatUserReader(LockContext context) {
        this.context = context;
    }


    @Override
    public boolean isExist(LockContext context) {

        int corpIncr = this.corpIncr.get();
        int userIncr = this.userIncr.get();
        boolean corpLimit = corpLimit(context, corpIncr);
        boolean uinLimit = uinLimit(context, userIncr);

        if (corpLimit && uinLimit) {
            // 结束
            return true;
        }
        // uin满了,递增企业id
        if (uinLimit) {
            this.userIncr.set(1);
            return corpLimit(context, this.corpIncr.incrementAndGet());
        }
        return false;
    }

    private static boolean uinLimit(LockContext context, int userIncr) {
        return context.getPerCorpUinSize() < userIncr;
    }

    private static boolean corpLimit(LockContext context, int corpIncr) {
        return context.getCorpSize() < corpIncr;
    }


    @Override
    public WechatUser read() {

        context.passCheck(true);
        if (isExist(context)) {
            return null;
        }

        int userIndex = this.userIncr.getAndIncrement();
        int corpIndex = this.corpIncr.get();
        WechatUser wechatUser = new WechatUser();
        wechatUser.setWechatUserId(prmaryIdIncr.getAndIncrement());
        wechatUser.setUin(getUinUserName(corpIndex, userIndex));
        wechatUser.setUserName(getUinUserName(corpIndex, userIndex));
        wechatUser.setNickName(getNickName(corpIndex, userIndex));
        wechatUser.setHeadImgUrl("https://wework.qpic.cn/bizmail/dFia1sLc95NX0gDBoZCPOiaU2PBoVhpQCpyNwlQmsZews73kC0vagk1w/0");
        wechatUser.setVerifyFlag(String.valueOf(0));
        wechatUser.setAdminUserId(context.getAdminUserId());
        wechatUser.setCorpId(WechatCorpReader.getCorpId(corpIndex));
        log.info("WechatUserWriter read, data: {}", wechatUser);
        return wechatUser;
    }

    public static String getUinUserName(int corpIndex, int userIndex) {
//        return "user_" + corpIndex + "_" + userIndex;
        return String.valueOf(userIndex);
    }

    public static int unBoxUinUserName(String uin) {
        return Integer.parseInt(uin);
//        return Integer.parseInt(uin.split("_")[2]);
    }


    private static String getNickName(int corpIndex, int userIndex) {
        return "nick_" + corpIndex + "_" + userIndex;
    }
}
