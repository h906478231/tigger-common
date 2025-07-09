package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact;

import cn.tigger.batchjob.autoconfigure.reader.GenDataItemReader;
import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatContact;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpReader;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserReader.getUinUserName;

/**
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatContactReader implements GenDataItemReader<WechatContactWrapper, LockContext> {

    private final AtomicInteger primary = new AtomicInteger(1);
    private final AtomicInteger corpIncr = new AtomicInteger(1);
    private final AtomicInteger userIncr = new AtomicInteger(1);
    private final AtomicInteger contactIncr = new AtomicInteger(1);

    private final LockContext context;

    public WechatContactReader(LockContext context) {
        this.context = context;
    }

    public static String getContactUserName(int corpIndex, int userIndex, int contactIndex) {
        String corpId = String.format("%02d", corpIndex);
        String userId = String.format("%04d", userIndex);
        String contactId = String.format("%05d", contactIndex);
        return "88888".concat(corpId).concat(userId).concat(contactId);
    }

    public static String getContactUserNickName(int corpIndex, int userIndex, int contactIndex) {
        return "压测客户".concat(String.valueOf(corpIndex)).concat("_").concat(String.valueOf(userIndex)).concat("_").concat(String.valueOf(contactIndex));
    }

    public static String getRoomUserName(int corpIndex, int userIndex, int contactIndex) {
        String corpId = String.format("%02d", corpIndex);
        String userId = String.format("%04d", userIndex);
        String contactId = String.format("%05d", contactIndex);
        return "R:".concat("99999").concat(corpId).concat(userId).concat(contactId);
    }

    public static String getRoomUserNickName(int corpIndex, int userIndex, int contactIndex) {
        return "测试群聊".concat(String.valueOf(userIndex)).concat("-").concat(String.valueOf(contactIndex));
    }

    @Override
    public boolean isExist(LockContext context) {
        return context.getUinSize() < userIncr.get();

    }

    @Override
    public WechatContactWrapper read() {
        context.passCheck(true);

        if (isExist(context)) {
            return null;
        }

        // 每个企业下, 托管账号下的 1)外部联系人 2)内部联系人 3)群聊
        int corpIndex = this.corpIncr.get();
        int userIndex = this.userIncr.getAndIncrement();
        List<WechatContact> contactList = new ArrayList<>();
        Integer contactIndex = 1;
        // 外部联系人
        for (Integer i = 0; i < context.getPerUinExternalContactSize(); i++) {
            WechatContact contact = buildContact(userIndex, corpIndex, contactIndex++ );
            contactList.add(contact);
        }

        // 内部联系人
        for (Integer i = 0; i < context.getPerUinInnerContactSize(); i++) {
            WechatContact contact = buildContact(userIndex, corpIndex, contactIndex++);
            contact.setIsOutContact(2);
            contactList.add(contact);
        }
        // 群聊
        for (Integer i = 0; i < context.getPerUinRoomSize(); i++) {
            WechatContact contact = buildContact(userIndex, corpIndex, i + 1);
            contact.setIsOutContact(2);
            contact.setRoomFlag(true);
            contact.setUserName(getRoomUserName(corpIndex, userIndex, i + 1));
            contact.setNickName(getRoomUserNickName(corpIndex, userIndex, i + 1));
            contactList.add(contact);
        }
        return new WechatContactWrapper(corpIndex, userIndex, contactList);
    }

    private WechatContact buildContact(int userIndex, int corpIndex, Integer contactIndex) {
        WechatContact contact = new WechatContact();
        contact.setWechatContactId(this.primary.getAndIncrement());
        contact.setWechatUserId(userIndex);
        contact.setUin(String.valueOf(0));
        contact.setUserName(getContactUserName(corpIndex, userIndex, contactIndex));
        contact.setNickName(getContactUserNickName(corpIndex, userIndex, contactIndex));
        contact.setHeadImgUrl("http://wework.qpic.cn/wwpic/33183_X1lCzQDgReebY8j_1650907252/0");
        contact.setRemarkName("");
        contact.setVerifyFlag("0");
        contact.setWechatUserName(getUinUserName(corpIndex, userIndex));
        contact.setContactFlag("1");
        contact.setWechatUserUin(getUinUserName(corpIndex, userIndex));
        // 内部联系人使用corpId = 企微号的corpId作为条件
        contact.setCorpId(WechatCorpReader.getCorpId(corpIndex));
        // 外部联系人使用isOutContact作为条件
        contact.setIsOutContact(1);
        contact.setIsCustomer(1);
        contact.setExternalUserId(getExternalUserId(corpIndex, userIndex, contactIndex));
        contact.setRoomFlag(false);
        return contact;
    }

    private String getExternalUserId(int corpIndex, int userIndex, int contactIndex) {
        return "external_".concat(String.valueOf(corpIndex)).concat("_").concat(String.valueOf(userIndex)).concat("_").concat(String.valueOf(contactIndex));
    }
}
