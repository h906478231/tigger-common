package cn.tigger.im.domain.session;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 修改备注DTO
 *
 * @author tigger
 * 2023/6/22 23:15
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRemarkDTO {


    /**
     * 会话id
     */
    @NotBlank(message = "会话id不能为空")
    private String sessionId;
    /**
     * 会话类型
     */
    @NotNull(message = "会话类型不能为空")
    private Integer sessionType;

    /**
     * 备注
     */
    @NotBlank(message = "备注不能为空")
    private String remark;

}
