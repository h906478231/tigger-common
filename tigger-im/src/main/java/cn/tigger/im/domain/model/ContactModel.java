package cn.tigger.im.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 联系人基础model
 *
 * @author tigger
 * 2023/6/8 15:31
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactModel {
    /**
     * 对象id
     */
    private String contactId;
    /**
     * 用户名
     */
    private String contactName;
    /**
     * 头像
     */
    private String avatar;

    /**
     * 好友备注
     */
    private String remark;


}
