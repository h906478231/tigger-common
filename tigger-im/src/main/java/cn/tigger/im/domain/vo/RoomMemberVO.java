package cn.tigger.im.domain.vo;

import cn.tigger.im.domain.model.ContactModel;
import cn.tigger.im.domain.model.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 群成员VO
 *
 * @author tigger
 * 2023/6/19 16:13
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class RoomMemberVO extends UserInfo {
    /**
     * 群成员id
     */
    private String userId;
    /**
     * 群成员username
     */
    private String username;
    /**
     * 是否群主
     */
    private Boolean masterFlag;
}
