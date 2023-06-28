package cn.tigger.im.core.ws.event.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;


/**
 * 添加好友请求事件data
 *
 * @author tigger
 * 2023/6/28 11:18
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddFriendReqEventData extends AbstractSocketEventData {

    /**
     * 主键id
     */
    private Long id;
    /**
     * 申请人头像
     */
    private String avatar;
    /**
     * 申请人id
     */
    private Long contactId;
    /**
     * {@link cn.tigger.im.enums.AddFriendReqStatus}
     */
    private Integer status;

    private String verifiy;

    private Long createTime;


}
