package cn.tigger.im.domain.friend;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一加粉请求DTO
 *
 * @author tigger
 * 2023/6/14 12:52
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgreeAddFriendDTO {
    /**
     * 主键id
     */
    private String id;

    /**
     * 联系人id
     */
    private String contactId;
    /**
     * 备注
     */
    private String remark;
}
