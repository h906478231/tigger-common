package cn.tigger.im.domain.session;

import cn.tigger.base.validate.annotion.ListValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 更新会话状态
 *
 * @author tigger
 * 2023/6/22 17:11
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSessionStatusDTO {


    /**
     * 会话id
     */
    @NotBlank(message = "会话id不能为空")
    private String sessionId;

    /**
     * 会话状态
     * {@link cn.tigger.im.enums.SessionStatus}
     */
//    @ListValue(vals = {"0", "1", "2", "1", "2", "3"})
    @NotNull(message = "会话状态不能为空")
    private Integer status;


}
