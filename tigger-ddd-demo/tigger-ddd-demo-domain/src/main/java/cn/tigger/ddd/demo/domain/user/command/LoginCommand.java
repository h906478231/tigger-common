package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 登录命令
 */
@Getter
@AllArgsConstructor
public final class LoginCommand {

    private final String username;
    private final String password;

}
