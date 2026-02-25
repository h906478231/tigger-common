package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 重置密码命令
 */
@Getter
@AllArgsConstructor
public final class ResetPasswordCommand {

    private final String username;
    private final String newPassword;
    private final String verificationToken;

}
