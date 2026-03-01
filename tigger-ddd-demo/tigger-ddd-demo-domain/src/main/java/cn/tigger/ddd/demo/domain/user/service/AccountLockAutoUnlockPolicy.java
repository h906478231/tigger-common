package cn.tigger.ddd.demo.domain.user.service;

import cn.tigger.ddd.demo.domain.user.command.UnlockAccountCommand;
import cn.tigger.ddd.demo.domain.user.event.AccountLockedEvent;
import lombok.AllArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 锁定到期自动解锁策略
 */
@Component
@AllArgsConstructor
public class AccountLockAutoUnlockPolicy {

    private final UnlockAccountCommand.Handler unlockAccountCommandHandler;

    /**
     * 监听锁定事件并触发解锁命令
     */
    @EventListener
    public void handleAccountLocked(AccountLockedEvent event) {
        UnlockAccountCommand command = new UnlockAccountCommand(event.getUserId(), null);
        unlockAccountCommandHandler.handle(command);
    }
}
