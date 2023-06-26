package cn.tigger.im.core.ws.event.res;

import cn.tigger.im.enums.SessionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * <p> 如果是单聊 ,则推送消息给对方,如果是群聊,则推送消息给所有不包含自己的群成员 </p>
 *
 * @author tigger
 * 2023/6/15 18:18
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReceiverMessageEventData extends AbstractMessageEventData {
    /**
     * 消息id
     * 这里给前端要给字符串,否则精度有问题
     */
    private String msgId;

    private String content;

    private Integer messageType;

    private String sendTime;

    private String sender;

    /**
     * 会话id
     */
    private String sessionId;

    private Integer status;

    private String msgToken;


    @Override
    public Integer getSessionType() {
        return SessionType.FRIEND.getCode();
    }
}
