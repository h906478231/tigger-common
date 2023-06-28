package cn.tigger.im.domain.session;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 创建会话DTO
 *
 * @author tigger
 * 2023/6/18 15:39
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateSessionDTO {

    /**
     * 会话id
     */
    @NotBlank(message = "会话id不能为空")
    private String sessionId;

    @NotNull(message = "会话类型不能为空")
    private Integer sessionType;

    @NotBlank(message = "联系人不能为空")
    private String contactId;


}
