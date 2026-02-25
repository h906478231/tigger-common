package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已锁定账号事件
 */
@Getter
public class AccountLockedEvent extends DomainEvent {

    private final String userId;
    private final LocalDateTime lockedAt;
    private final LocalDateTime lockedUntil;
    private final int lockCount;

    public AccountLockedEvent(String userId, LocalDateTime lockedAt,
                         LocalDateTime lockedUntil, int lockCount) {
        super("UserAccount", userId);
        this.userId = userId;
        this.lockedAt = lockedAt;
        this.lockedUntil = lockedUntil;
        this.lockCount = lockCount;
    }
}
