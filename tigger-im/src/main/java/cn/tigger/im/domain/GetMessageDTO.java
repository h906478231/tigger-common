package cn.tigger.im.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 获取消息列表DTO
 *
 * @author tigger
 * 2023/6/9 18:30
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetMessageDTO {

    /**
     * 联系人id
     */
    private Long contactId;
    /**
     * 会话类型
     */
    private Integer sessionType;
    /**
     * 会话id
     */
    private Long sessionId;
}
