package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 修改密码命令
 */
@Getter
@AllArgsConstructor
public final class ChangePasswordCommand {

    private final String userId;
    private final String oldPassword;
    private final String newPassword;

}
