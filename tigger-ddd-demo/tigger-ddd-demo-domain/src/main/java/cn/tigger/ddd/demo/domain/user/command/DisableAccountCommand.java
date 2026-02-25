package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 禁用账号命令
 */
@Getter
@AllArgsConstructor
public final class DisableAccountCommand {

    private final String targetUserId;
    private final String reason;
    private final String operatorId;

}
