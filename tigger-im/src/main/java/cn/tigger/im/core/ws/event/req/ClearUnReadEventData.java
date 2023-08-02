package cn.tigger.im.core.ws.event.req;

import cn.tigger.im.core.ws.event.res.AbstractSocketEventData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 已读消息data
 * {tip: 目前只有号有消息需要处理}
 *
 * @author tigger
 * 2023/6/15 18:18
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClearUnReadEventData extends AbstractSocketEventData {
    /**
     * 用户id
     */
    private String userId;
    /**
     * 会话id
     */
    private String sessionId;
    /**
     * 会话类型
     */
    private Integer sessionType;

}
