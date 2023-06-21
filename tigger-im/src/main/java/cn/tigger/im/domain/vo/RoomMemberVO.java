package cn.tigger.im.domain.vo;

import cn.tigger.im.domain.model.ContactModel;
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
public class RoomMemberVO extends ContactModel {
    /**
     * 是否群主
     */
    private Boolean masterFlag;
}
