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
    private String sessionId;

    /**
     * 会话类型
     * {@link SessionType}
     */
    private Integer sessionType;
    /**
     * 会话状态
     * {@link cn.tigger.im.enums.SessionStatus}
     */
    private Integer status;

}
