package cn.tigger.im.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 消息模型
 *
 * @author hu
 * 2023/6/12 0:39
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageModel {


    /**
     * 消息id
     * 这里给前端要给字符串,否则精度有问题
     */
    private String msgId;
    /**
     * 消息发送者
     */
    private String sender;

    /**
     * 消息接收者
     */
    private String receiver;


    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型
     */
    private Integer messageType;

    /**
     * 消息发送时间
     */
    private String sendTime;

    /**
     * 消息发送状态
     */
    private Integer status;

    /**
     * 是否已读
     */
    private Boolean readFlag;

    private String extra;

}
