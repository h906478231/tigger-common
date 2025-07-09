package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser;

import cn.tigger.batchjob.autoconfigure.reader.GenDataItemReader;
import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUser;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUserExtend;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUserInfo;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUserIpadMeta;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpReader;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatUserReader implements GenDataItemReader<WechatUserAgg, LockContext> {

    private final LockContext context;
    private final AtomicInteger prmaryIdIncr = new AtomicInteger(1);
    private final AtomicInteger corpIncr = new AtomicInteger(1);
    private final AtomicInteger userIncr = new AtomicInteger(1);

    public WechatUserReader(LockContext context) {
        this.context = context;
    }

    private static boolean uinLimit(LockContext context, int userIncr) {
        return context.getPerCorpUinSize() < userIncr;
    }

    private static boolean corpLimit(LockContext context, int corpIncr) {
        return context.getCorpSize() < corpIncr;
    }

    public static String getUinUserName(int corpIndex, int userIndex) {
        long begin = 2288800000000000L;
        return String.valueOf(begin + Long.parseLong(String.valueOf(userIndex)));
    }

    public static int unBoxUinUserName(String uin) {
        return Integer.parseInt(uin);
        //        return Integer.parseInt(uin.split("_")[2]);
    }

    public static String getNickName(int corpIndex, int userIndex) {
        //        return "nick_" + corpIndex + "_" + userIndex;
        return "压测企微号" + "-" + userIndex;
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

    @Override
    public WechatUserAgg read() {

        context.passCheck(true);
        if (isExist(context)) {
            return null;
        }

        int userIndex = this.userIncr.getAndIncrement();
        int corpIndex = this.corpIncr.get();


        WechatUser wechatUser = createUser(corpIndex, userIndex);
        WechatUserExtend wechatUserExtend = createUserExtend(wechatUser);
        WechatUserInfo wechatUserInfo = createUserInfo(wechatUser);
        WechatUserIpadMeta wechatUserIpadMeta = createUserIpadMeta(wechatUser, wechatUserInfo);
        return new WechatUserAgg(wechatUser, wechatUserExtend, wechatUserInfo, wechatUserIpadMeta);
    }

    private WechatUserIpadMeta createUserIpadMeta(WechatUser wechatUser, WechatUserInfo wechatUserInfo) {
        String deviceId = "cc08b26f-643a-4d14-b6ec-4c54c87513f1";
        String loginType = "qrcode";
        return new WechatUserIpadMeta(
                deviceId,
                loginType,
                wechatUser.getAdminUserId().toString(),
                Long.valueOf(wechatUser.getUin()),
                wechatUser.getUserName(),
                wechatUserInfo
        );
    }

    private WechatUserInfo createUserInfo(WechatUser wechatUser) {

        return new WechatUserInfo(
                wechatUser.getUserName(),
                wechatUser.getCorpId(),
                wechatUser.getHeadImgUrl(),
                wechatUser.getMqServerId(),
                Long.valueOf(wechatUser.getUin()),
                wechatUser.getNickName(),
                "ipad",
                wechatUser.getChildId(),
                Integer.valueOf(wechatUser.getVerifyFlag()),
                wechatUser.getServerId());
    }

    private WechatUserExtend createUserExtend(WechatUser wechatUser) {
        return new WechatUserExtend(wechatUser);
    }

    private WechatUser createUser(int corpIndex, int userIndex) {
        WechatUser wechatUser = new WechatUser();
        wechatUser.setWechatUserId(prmaryIdIncr.getAndIncrement());
        wechatUser.setUin(getUinUserName(corpIndex, userIndex));
        wechatUser.setUserName(getUinUserName(corpIndex, userIndex));

        wechatUser.setNickName(getNickName(corpIndex, userIndex));
        wechatUser.setHeadImgUrl("https://wework.qpic.cn/bizmail/dFia1sLc95NX0gDBoZCPOiaU2PBoVhpQCpyNwlQmsZews73kC0vagk1w/0");
        wechatUser.setVerifyFlag(String.valueOf(0));
        wechatUser.setAdminUserId(context.getAdminUserId());
        wechatUser.setStatus(1);
        wechatUser.setServerId("Ipad_001");
        wechatUser.setChildId("05");
        wechatUser.setMqServerId("Ipad_001_05");
        wechatUser.setCorpId(WechatCorpReader.getCorpId(corpIndex));
        wechatUser.setAccountType(1);
        return wechatUser;
    }
}
