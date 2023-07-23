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
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactModel extends UserInfo{
    /**
     * 对象id
     */
    protected String contactId;
    /**
     * 用户名
     */
    protected String contactName;

}
