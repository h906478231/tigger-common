package cn.tigger.im.domain.session;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 更新未读DTO
 *
 * @author tigger
 * 2023/6/24 18:00
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUnReadDTO {

    /**
     * 会话id
     */
    @NotBlank
    private String sessionId;
    /**
     * 会话类型
     */
    @NotNull
    private Integer sessionType;
}
