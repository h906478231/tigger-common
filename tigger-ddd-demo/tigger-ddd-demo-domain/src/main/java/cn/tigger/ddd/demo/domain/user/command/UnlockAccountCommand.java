package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 解锁账号命令
 * <p>operatorId 为 null 表示系统自动解锁，非 null 表示管理员手动解锁</p>
 */
@Getter
@AllArgsConstructor
public final class UnlockAccountCommand {

    private final String userId;
    private final String operatorId;

}
