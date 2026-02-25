package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 换绑邮箱命令
 */
@Getter
@AllArgsConstructor
public final class RebindEmailCommand {

    private final String userId;
    private final String newEmail;
    private final String verificationToken;

}
