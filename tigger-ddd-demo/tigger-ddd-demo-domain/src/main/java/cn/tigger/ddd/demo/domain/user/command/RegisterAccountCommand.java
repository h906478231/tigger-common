package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 注册账号命令
 */
@Getter
@AllArgsConstructor
public final class RegisterAccountCommand {

    private final String username;
    private final String password;
    private final String email;
    private final String phone;
    private final String verificationToken;

}
