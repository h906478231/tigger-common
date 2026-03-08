package cn.tigger.ddd.demo.domain.account.service;

import cn.tigger.ddd.demo.domain.account.api.UnlockAccountCommandHandler;
import cn.tigger.ddd.demo.domain.account.command.UnlockAccountCommand;
import cn.tigger.ddd.demo.domain.account.event.AccountLockedEvent;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@AllArgsConstructor
public class AccountLockAutoUnlockPolicy {

    private final UnlockAccountCommandHandler unlockAccountCommandHandler;

    public boolean shouldTrigger(AccountLockedEvent event, LocalDateTime now) {
        return event.getLockedUntil() != null && !now.isBefore(event.getLockedUntil());
    }

    public void triggerIfDue(AccountLockedEvent event, LocalDateTime now) {
        if (!shouldTrigger(event, now)) {
            return;
        }
        unlockAccountCommandHandler.handle(new UnlockAccountCommand(event.getUserId(), null));
    }
}