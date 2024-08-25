package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact;

import cn.tigger.batchjob.autoconfigure.gendata.GenDataItemReader;
import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatContact;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpReader;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserReader.getUinUserName;

/**
 *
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

        // TODO: 2023/12/14 只创建一个企业
        int corpIndex = this.corpIncr.get();
        int userIndex = this.userIncr.getAndIncrement();
        List<WechatContact> contactList = new ArrayList<>();
        for (Integer contactIndex = 1; contactIndex <= context.getPerUinContactSize(); contactIndex++) {
            WechatContact contact = new WechatContact();
            contact.setWechatContactId(this.primary.getAndIncrement());
            contact.setWechatUserId(userIndex);
            contact.setUin(getUinUserName(corpIndex, userIndex));
            contact.setUserName(getContactUserName(corpIndex, userIndex, contactIndex));
            contact.setNickName(getContactNickName(corpIndex, userIndex, contactIndex));
            contact.setHeadImgUrl("http://wework.qpic.cn/wwpic/33183_X1lCzQDgReebY8j_1650907252/0");
            contact.setIsDelete(0);
            contact.setWechatUserName(getUinUserName(corpIndex, userIndex));
            contact.setContactFlag("1");
            contact.setWechatUserUin(getUinUserName(corpIndex, userIndex));
            // 内部联系人使用corpId = 企微号的corpId作为条件
            contact.setCorpId(WechatCorpReader.getCorpId(corpIndex));
            // 外部联系人使用isOutContact作为条件
            contact.setIsOutContact(1);
            contact.setExternalUserId(getExternalUserId(corpIndex, userIndex, contactIndex));
            contactList.add(contact);
        }


        return new WechatContactWrapper(contactList);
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
