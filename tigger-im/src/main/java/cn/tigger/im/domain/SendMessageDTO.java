package cn.tigger.im.domain;

import cn.tigger.im.enums.SessionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 发送消息DTO
 *
 * @author hu
 * 2023/6/12 22:34
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageDTO {

    /**
     * 消息内容
     */
    @NotBlank
    private String content;

    /**
     * 消息类型
     */
    @NotNull
    private Integer messageType;

    /**
     * 联系人id
     */
    @NotBlank
    private String contactId;

    /**
     * 会话类型
     */
    @NotNull
    private Integer sessionType;

    @NotBlank
    private String msgToken;

    private String extra;

    public void valid() {

        SessionType.validCode(this.sessionType);


    }
}
