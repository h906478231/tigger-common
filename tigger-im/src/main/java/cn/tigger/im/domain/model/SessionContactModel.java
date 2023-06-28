package cn.tigger.im.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会话联系人model
 *
 * @author tigger
 * 2023/6/28 17:56
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionContactModel {

    /**
     * 会话id
     */
    private Long sessionId;

    /**
     * 所属会话人id
     */
    private Long userId;

    /**
     * 联系人id
     */
    private Long contactId;

}
