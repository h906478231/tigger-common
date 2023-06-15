package cn.tigger.im.domain.friend;

import cn.tigger.im.domain.model.ContactModel;
import cn.tigger.im.enums.AddFriendReqStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 添加好友请求列表VO
 *
 * @author hu
 * 2023/6/14 0:46
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddFriendReqVO extends ContactModel {

    /**
     * 主键id
     */
    private String id;

    /**
     * {@link AddFriendReqStatus}
     * 请求添加好友记录状态
     */
    private Integer status;
    /**
     * 验证信息
     */
    private String verifiy;

}
