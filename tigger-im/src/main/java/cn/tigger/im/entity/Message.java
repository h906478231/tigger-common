package cn.tigger.im.entity;

import cn.tigger.im.enums.MessageType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * 单聊记录(Message)表实体类
 *
 * @author tigger
 * @since 2023-04-27 14:47:58
 */
@Builder
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_message")
public class Message extends Model<Message> {
    private static final String AGREE_HELLO_CONTENT = "我通过了你的好友验证请求，现在我们可以开始聊天了";
    /**
     * id
     */
    private Long id;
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
    /**
     * 已读标志, 默认0: 未读
     */
    private Integer readFlag;

    /**
     * 接受好友申请推送的打招呼消息体
     *
     * @param userId          用户id
     * @param senderSessionId 用户对好友的sessionId
     */
    public static Message buildAgreeAddFriendMessage(Long userId, Long senderSessionId) {
        Message message = new Message();
        message.setSender(userId);
        message.setContent(AGREE_HELLO_CONTENT);
        message.setMessageType(MessageType.TEXT.getCode());
        message.setCreateTime(new Date());
        message.setSessionId(senderSessionId);
        return message;
    }


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.id;
    }
}

