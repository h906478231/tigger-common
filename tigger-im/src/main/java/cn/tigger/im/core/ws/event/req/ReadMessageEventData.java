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
public class ReadMessageEventData extends AbstractSocketEventData {

    /**
     * 消息id列表
     */
    private List<String> idList;

    /**
     * 联系人id
     */
    private String contactId;


}
