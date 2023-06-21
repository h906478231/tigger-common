package cn.tigger.im.domain.vo;

import cn.tigger.im.domain.model.SessionModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 会话消息VO
 *
 * @author tigger
 * 2023/6/8 19:40
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactSessionMessageVO extends SessionModel {

    /**
     * 预览消息
     */
    private String content;

    /**
     * 消息类型
     */
    private Integer messageType;
    /**
     * 未读消息数
     */
    private Integer unReadNum;

    /**
     * 最后一条消息时间
     */
    private String lastMsgTime;
    /**
     * 最后一条消息发送者id
     */
    private String lastMsgSendUserId;
    /**
     * 最后一条消息发送者名称
     */
    private String lastMsgSendUserName;


}
