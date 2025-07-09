package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.message;

import cn.tigger.batchjob.autoconfigure.reader.GenDataItemReader;
import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.message.*;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserReader;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 联系人消息reader
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatContactMessageReader implements GenDataItemReader<WechatContactMessageWrapper, LockContext> {

    private final AtomicInteger corpIncr = new AtomicInteger(1);
    private final AtomicInteger userIncr = new AtomicInteger(1);
    //    private final AtomicInteger contactIncr = new AtomicInteger(1);
    //    private final AtomicInteger msgIncr = new AtomicInteger(1);

    private final LockContext context;

    public WechatContactMessageReader(LockContext context) {
        this.context = context;
    }

    public static Long buildMsgId(int corpIndex, int userIndex , int contactIndex, int msgIndex) {
        String corpId = String.format("%02d", corpIndex);
        String userId = String.format("%04d", userIndex);
        String contactId = String.format("%05d", contactIndex);
        String msgId = String.format("%05d", msgIndex);
        return Long.valueOf("3".concat(corpId).concat(userId).concat(contactId).concat(msgId));
    }

    public static Long buildRoomMsgId(int corpIndex, int userIndex , int contactIndex, int msgIndex) {
        String corpId = String.format("%02d", corpIndex);
        String userId = String.format("%04d", userIndex);
        String contactId = String.format("%05d", contactIndex);
        String msgId = String.format("%05d", msgIndex);
        return Long.valueOf("4".concat(corpId).concat(userId).concat(contactId).concat(msgId));
    }

    @Override
    public boolean isExist(LockContext context) {
        if (context.getCorpSize() < corpIncr.get()) {
            return true;
        }
        return context.getUinSize() < userIncr.get();
    }

    /**
     * 处理, 某个托管账号uin 下的联系人会话列表
     *
     * @return
     */
    @Override
    public WechatContactMessageWrapper read() {
        context.passCheck(true);

        if (isExist(context)) {
            return null;
        }
        int perUinContactMessageLimitSize = context.getPerUinContactMessageLimitSize();
        int perUinContactRoomMessageLimitSize = context.getPerUinContactRoomMessageLimitSize();

        int corpIndex = corpIncr.get();
        int userIndex = this.userIncr.getAndIncrement();
        List<ContactHistoryMessage> friends = new ArrayList<>();        // 内部联系人
        List<ContactRoomHistoryMessage> rooms = new ArrayList<>();       // 群聊
        Integer contactIndex = 1;
        // 外部联系人
        for (Integer i = 0; i < context.getPerUinExternalContactSize(); i++) {
            int contactIndexFinal = contactIndex++;
            for (int i1 = 0; i1 < perUinContactMessageLimitSize; i1++) {
                Integer msgIncr = i1 + 1;
                ContactHistoryMessage message = buildMessage(corpIndex, userIndex, contactIndexFinal, msgIncr);
                friends.add(message);
            }
        }


        // 内部联系人
        for (Integer i = 0; i < context.getPerUinInnerContactSize(); i++) {
            int contactIndexFinal = contactIndex++;
            for (int i1 = 0; i1 < perUinContactMessageLimitSize; i1++) {
                Integer msgIncr = i1 + 1;
                ContactHistoryMessage message = buildMessage(corpIndex, userIndex, contactIndexFinal, msgIncr);
                friends.add(message);
            }

        }
        // 群聊
        for (Integer i = 0; i < context.getPerUinRoomSize(); i++) {
            int contactIndexFinal = i + 1;
            for (int i1 = 0; i1 < perUinContactRoomMessageLimitSize; i1++) {
                Integer msgIncr = i1 + 1;
                ContactRoomHistoryMessage message = buildRoomMessage(corpIndex, userIndex, contactIndexFinal, msgIncr);
                rooms.add(message);
            }
        }
        return new WechatContactMessageWrapper(
                friends,
                rooms

        );
    }

    private ContactRoomHistoryMessage buildRoomMessage(int corpIndex, int userIndex , int contactIndex, int msgIndex) {
        ContactRoomHistoryMessage contactRoomHistoryMessage = new ContactRoomHistoryMessage();

        String uin = WechatUserReader.getUinUserName(corpIndex, userIndex);
        String nickName = WechatUserReader.getNickName(corpIndex, userIndex);
        String contactUserName = WechatContactReader.getRoomUserName(corpIndex, userIndex, contactIndex);
        String contactUserNickName = WechatContactReader.getRoomUserNickName(corpIndex, userIndex, contactIndex);
        Long msgId = buildRoomMsgId(corpIndex, userIndex , contactIndex, msgIndex);

        contactRoomHistoryMessage.setFromMember("");
        contactRoomHistoryMessage.setFromMemberInfo(new FromMemberInfo());

        contactRoomHistoryMessage.setMsgId(msgId);
        contactRoomHistoryMessage.setAppInfo(String.valueOf(msgId));
        contactRoomHistoryMessage.setMsgTime(new Date().getTime());
        contactRoomHistoryMessage.setAdminUserId(-1);
        contactRoomHistoryMessage.setUin(uin);
        contactRoomHistoryMessage.setWechatUserName(uin);
        contactRoomHistoryMessage.setWechatUserNickName(nickName);
        contactRoomHistoryMessage.setContactName(contactUserName);
        contactRoomHistoryMessage.setMsgSourceCd(11);
        contactRoomHistoryMessage.setTo(contactUserName);
        contactRoomHistoryMessage.setToInfo(new ToInfo(contactUserNickName, ""));
        contactRoomHistoryMessage.setFrom(uin);
        contactRoomHistoryMessage.setFromInfo(new FromInfo(nickName, ""));
        contactRoomHistoryMessage.setMsgType("1");
        contactRoomHistoryMessage.setAppMsgType("");
        contactRoomHistoryMessage.setContent(String.valueOf(msgId));
        contactRoomHistoryMessage.setUrl("");
        contactRoomHistoryMessage.setFileName("");
        contactRoomHistoryMessage.setFileSize(0);
        contactRoomHistoryMessage.setShareAdminUserId(0L);
        return contactRoomHistoryMessage;
    }

    private ContactHistoryMessage buildMessage(int corpIndex, int userIndex, int contactIndex, int msgIndex) {
        ContactHistoryMessage contactHistoryMessage = new ContactHistoryMessage();
        String uin = WechatUserReader.getUinUserName(corpIndex, userIndex);
        String nickName = WechatUserReader.getNickName(corpIndex, userIndex);
        String contactUserName = WechatContactReader.getContactUserName(corpIndex, userIndex, contactIndex);
        String contactUserNickName = WechatContactReader.getContactUserNickName(corpIndex, userIndex, contactIndex);
        Long msgId = buildMsgId(corpIndex, userIndex, contactIndex, msgIndex);

        contactHistoryMessage.setMsgId(msgId);
        contactHistoryMessage.setAppInfo(String.valueOf(msgId));
        contactHistoryMessage.setMsgTime(new Date().getTime());
        contactHistoryMessage.setAdminUserId(-1);
        contactHistoryMessage.setUin(uin);
        contactHistoryMessage.setWechatUserName(uin);
        contactHistoryMessage.setWechatUserNickName(nickName);
        contactHistoryMessage.setContactName(contactUserName);
        contactHistoryMessage.setMsgSourceCd(11);
        contactHistoryMessage.setTo(contactUserName);
        contactHistoryMessage.setToInfo(new ToInfo(contactUserNickName, ""));
        contactHistoryMessage.setFrom(uin);
        contactHistoryMessage.setFromInfo(new FromInfo(nickName, ""));
        contactHistoryMessage.setMsgType("1");
        contactHistoryMessage.setAppMsgType(null);
        contactHistoryMessage.setContent(String.valueOf(msgId));
        contactHistoryMessage.setUrl("");
        contactHistoryMessage.setFileName("");
        contactHistoryMessage.setFileSize(0);
        contactHistoryMessage.setShareAdminUserId(0L);
        return contactHistoryMessage;
    }
}
