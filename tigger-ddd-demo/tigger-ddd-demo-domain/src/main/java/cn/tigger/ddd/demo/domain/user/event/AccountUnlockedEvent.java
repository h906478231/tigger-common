package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已解锁账号事件
 * <p>unlockedBy 为 "SYSTEM" 表示系统自动解锁，否则为管理员ID</p>
 */
@Getter
public class AccountUnlockedEvent extends DomainEvent {

    private final String userId;
    private final LocalDateTime unlockedAt;
    private final String unlockedBy;

    public AccountUnlockedEvent(String userId, LocalDateTime unlockedAt, String unlockedBy) {
        super("UserAccount", userId);
        this.userId = userId;
        this.unlockedAt = unlockedAt;
        this.unlockedBy = unlockedBy;
    }
}
