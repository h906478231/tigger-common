package cn.tigger.im.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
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

    private String content;

    private Integer msgType;

    private String sendTime;

    private String sender;

    private String receiver;

    private Boolean readFlag;

}
