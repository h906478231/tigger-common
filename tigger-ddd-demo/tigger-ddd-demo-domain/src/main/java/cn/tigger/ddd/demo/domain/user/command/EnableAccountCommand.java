package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 启用账号命令
 */
@Getter
@AllArgsConstructor
public final class EnableAccountCommand {

    private final String targetUserId;
    private final String operatorId;

}
