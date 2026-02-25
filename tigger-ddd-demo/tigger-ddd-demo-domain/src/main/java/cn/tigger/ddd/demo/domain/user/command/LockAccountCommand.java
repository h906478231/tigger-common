package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 锁定账号命令
 */
@Getter
@AllArgsConstructor
public final class LockAccountCommand {

    private final String userId;
}
