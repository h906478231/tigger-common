package cn.tigger.im.domain.model;

import cn.tigger.im.enums.SessionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 最近会话model
 *
 * @author tigger
 * 2023/6/8 19:37
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionModel extends ContactModel {

    /**
     * 会话主键id
     */
    private Long sessionId;

    /**
     * 会话类型
     * {@link SessionType}
     */
    private Integer sessionType;

    /**
     * 联系人备注
     */
    private String contactRemark;

}
