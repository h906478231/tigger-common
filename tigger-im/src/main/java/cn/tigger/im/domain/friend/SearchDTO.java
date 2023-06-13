package cn.tigger.im.domain.friend;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author tigger
 * 2023/6/13 13:09
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchDTO {

    /**
     * 联系人手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String phoneNumber;
}
