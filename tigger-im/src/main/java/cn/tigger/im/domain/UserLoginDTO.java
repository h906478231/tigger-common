package cn.tigger.im.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录DTO
 *
 * @author tigger
 * 2023/4/27 14:51
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginDTO {

    private String account;

    private String password;

}
