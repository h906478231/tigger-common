package cn.tigger.im.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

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
    @NotBlank
    private String contactId;
    /**
     * 会话类型
     */
    @NotNull
    private Integer sessionType;
}
