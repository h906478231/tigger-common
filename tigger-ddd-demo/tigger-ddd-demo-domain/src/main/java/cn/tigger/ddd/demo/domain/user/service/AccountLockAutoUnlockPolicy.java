package cn.tigger.ddd.demo.domain.user.service;

import cn.tigger.ddd.demo.domain.user.command.UnlockAccountCommand;
import cn.tigger.ddd.demo.domain.user.event.AccountLockedEvent;

/**
 * 锁定到期自动解锁策略
 */
public class AccountLockAutoUnlockPolicy {

    /**
     * 根据锁定事件生成解锁命令（由调度器在延时后执行）
     */
    public UnlockAccountCommand on(AccountLockedEvent event) {
        return new UnlockAccountCommand(event.getUserId(), null);
    }
}
