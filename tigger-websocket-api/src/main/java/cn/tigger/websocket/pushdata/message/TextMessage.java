package cn.tigger.websocket.pushdata.message;

import lombok.Data;

/**
 * 文本消息
 *
 * @author hu
 * 2022/12/29 16:16
 **/
@Data
public class TextMessage {

    /**
     * 文本消息
     */
    private String text;

    private Long time;

    private String from;

}
