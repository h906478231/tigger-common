package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 换绑手机号命令
 */
@Getter
@AllArgsConstructor
public final class RebindPhoneCommand {

    private final String userId;
    private final String newPhone;
    private final String verificationToken;

}
