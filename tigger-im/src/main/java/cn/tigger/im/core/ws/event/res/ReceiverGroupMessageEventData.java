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
public class ReceiverGroupMessageEventData extends ReceiverMessageEventData {


    /**
     * 群id
     */
    private String roomId;

    @Override
    public Integer getSessionType() {
        return SessionType.CHAT_ROOM.getCode();
    }

}
