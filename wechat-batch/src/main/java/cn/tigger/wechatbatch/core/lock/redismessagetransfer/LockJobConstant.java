package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

/**
 *
 * @author tigger
 * 2024/9/19 17:48
 **/
public class LockJobConstant {

    public static final String MESSAGE_KEY = "messageKey";
    public static final String REDIS_MESSAGE_RECORD_KEY = "*:messageRecord:*";
    //IPAD 群标识
    public static final String EXCLUDE_IPAD_CHAT_ROOM_REGULAR = ".*@chatroom";
    //WEB 群标识
    public static final String EXCLUDE_WEB_CHAT_ROOM_REGULAR = "@@.*";
}
