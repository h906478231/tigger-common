package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccountLockedEvent extends DomainEvent {

    private final UserId userId;
    private final int lockCount;
    private final LocalDateTime lockedUntil;
    private final LocalDateTime occurredAt;

    public AccountLockedEvent(UserId userId, int lockCount, LocalDateTime lockedUntil, LocalDateTime occurredAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.lockCount = lockCount;
        this.lockedUntil = lockedUntil;
        this.occurredAt = occurredAt;
    }
}