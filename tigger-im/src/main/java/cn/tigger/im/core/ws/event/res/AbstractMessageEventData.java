package cn.tigger.im.core.ws.event.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 消息事件
 *
 * @author tigger
 * 2023/6/25 13:08
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class AbstractMessageEventData extends AbstractSocketEventData{
    /**
     * 会话类型
     */
    protected Integer sessionType;

    public abstract Integer getSessionType() ;
}
