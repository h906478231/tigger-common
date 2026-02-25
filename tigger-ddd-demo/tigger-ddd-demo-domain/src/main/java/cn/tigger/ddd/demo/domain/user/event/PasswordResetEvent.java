package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已重置密码事件
 */
@Getter
public class PasswordResetEvent extends DomainEvent {

    private final String userId;
    private final LocalDateTime resetAt;

    public PasswordResetEvent(String userId, LocalDateTime resetAt) {
        super("UserAccount", userId);
        this.userId = userId;
        this.resetAt = resetAt;
    }
}
