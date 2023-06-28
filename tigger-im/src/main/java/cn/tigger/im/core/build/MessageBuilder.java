package cn.tigger.im.core.build;

import cn.hutool.core.bean.BeanUtil;
import cn.tigger.im.entity.Message;
import cn.tigger.im.enums.MessageType;
import lombok.Data;

import java.util.Date;

/**
 * 消息构建器
 *
 * @author tigger
 * 2023/6/26 23:13
 **/
@Data
public class MessageBuilder {
    private static final String AGREE_HELLO_CONTENT = "我通过了你的好友验证请求，现在我们可以开始聊天了";
    private static final String BE_DELETE_CONTENT = "对方开启了联系人验证, 你还不是他(她)的联系人.请先发送联系人验证请求, 对方验证通过后, 才能聊天.";
    private static final String BE_BLACK_CONTENT = "对方已拒收你的消息";


    /**
     * 消息发送者id
     */
    private Long sender;
    /**
     * 内容
     */
    private String content;
    /**
     * 消息类型
     */
    private Integer messageType;

    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 会话id
     */
    private Long sessionId;

    private MessageBuilder() {
    }

    public static MessageBuilder builder() {
        return new MessageBuilder();
    }


    public MessageBuilder beDeleteMessage(Long senderSessionId) {
        this.content = BE_DELETE_CONTENT;
        this.messageType = MessageType.SYSTEM_BE_DELETE_FRIEND.getCode();
        this.sessionId = senderSessionId;
        this.createTime = new Date();
        return this;
    }

    public MessageBuilder beBlackMessage(Long senderSessionId) {
        this.content = BE_BLACK_CONTENT;
        this.messageType = MessageType.SYSTEM_BE_BLACK_FRIEND.getCode();
        this.sessionId = senderSessionId;
        this.createTime = new Date();
        return this;
    }

    public MessageBuilder agreeAddFriendMessage(Long userId, Long senderSessionId) {
        this.sender = userId;
        this.content = AGREE_HELLO_CONTENT;
        this.messageType = MessageType.TEXT.getCode();
        this.sessionId = senderSessionId;
        this.createTime = new Date();
        return this;
    }


    public Message build() {
        Message message = new Message();
        BeanUtil.copyProperties(this, message);
        return message;
    }


}
