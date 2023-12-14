package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact;

import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatContact;
import cn.tigger.batchjob.core.datagen.common.GenDataItemReader;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;

import static cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserReader.getUinUserName;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatContactReader implements GenDataItemReader<WechatContact> {

    private final AtomicInteger primary = new AtomicInteger(1);
    private final AtomicInteger corpIncr = new AtomicInteger(1);
    private final AtomicInteger userIncr = new AtomicInteger(1);
    private final AtomicInteger contactIncr = new AtomicInteger(1);

    private final LockContext context;

    public WechatContactReader(LockContext context) {
        this.context = context;
    }


    @Override
    public boolean isExist(LockContext context) {
        int corpIncr = this.corpIncr.get();
        int userIncr = this.userIncr.get();
        int contactIncr = this.contactIncr.get();
        boolean corpLimit = corpLimit(context, corpIncr);
        boolean uinLimit = uinLimit(context, userIncr);
        boolean contactLimit = contactLimit(context, contactIncr);

        if (corpLimit && uinLimit && contactLimit) {
            // 结束
            return true;
        }
        // 联系人下标满了,初始化为1
        if (contactLimit) {
            this.contactIncr.set(1);
            this.userIncr.incrementAndGet();
            return uinLimit(context, this.userIncr.get()) || corpLimit(context, this.corpIncr.get());
        } else if (uinLimit) {
            // 初始化企微号下标
            this.userIncr.set(1);
            this.corpIncr.incrementAndGet();
            return corpLimit(context, this.corpIncr.get());
        }
        return corpLimit(context, this.corpIncr.get());
    }

    private boolean contactLimit(LockContext context, int contactIncr) {
        return context.getPerUinContactSize() < contactIncr;
    }

    private static boolean uinLimit(LockContext context, int userIncr) {
        return context.getUinSize() < userIncr;
    }

    private static boolean corpLimit(LockContext context, int corpIncr) {
        return context.getCorpSize() < corpIncr;
    }


    @Override
    public WechatContact read() {
        context.passCheck(true);

        if (isExist(context)) {
            return null;
        }

        int corpIndex = this.corpIncr.get();
        int userIndex = this.userIncr.get();
        int contactIndex = contactIncr.getAndIncrement();
        WechatContact contact = new WechatContact();
        contact.setWechatContactId(this.primary.getAndIncrement());
        contact.setWechatUserId(getWechatUserIdByCorpId(corpIndex, context.getPerCorpUinSize(), userIndex));
        contact.setUin(getUinUserName(corpIndex, userIndex));
        contact.setUserName(getContactUserName(corpIndex, userIndex, contactIndex));
        contact.setNickName(getContactNickName(corpIndex, userIndex, contactIndex));
        contact.setHeadImgUrl("http://wework.qpic.cn/wwpic/33183_X1lCzQDgReebY8j_1650907252/0");
        contact.setIsDelete(0);
        contact.setWechatUserName(getUinUserName(corpIndex, userIndex));
        contact.setContactFlag("1");
        contact.setWechatUserUin(getUinUserName(corpIndex, userIndex));
        // 内部联系人使用corpId = 企微号的corpId作为条件
        contact.setCorpId(contact.getCorpId());
        // 外部联系人使用isOutContact作为条件
        contact.setIsOutContact(1);
        contact.setExternalUserId(getExternalUserId(corpIndex, userIndex, contactIndex));
        return contact;
    }

    private Integer getWechatUserIdByCorpId(int corpIncr, Integer perCorpUinSize, int userIncr) {
        return corpIncr * perCorpUinSize + userIncr;
    }

    private String getExternalUserId(int corpIndex, int userIndex, int contactIndex) {
        return "external_".concat(String.valueOf(corpIndex)).concat("_").concat(String.valueOf(userIndex)).concat("_").concat(String.valueOf(contactIndex));
    }

    public static String getContactUserName(int corpIndex, int userIndex, int contactIndex) {
        return "contact_".concat(String.valueOf(corpIndex)).concat("_").concat(String.valueOf(userIndex)).concat("_").concat(String.valueOf(contactIndex));
    }

    private String getContactNickName(int corpIndex, int userIndex, int contactIndex) {
        return "nick_".concat(String.valueOf(corpIndex)).concat("_").concat(String.valueOf(userIndex)).concat("_").concat(String.valueOf(contactIndex));
    }

}
