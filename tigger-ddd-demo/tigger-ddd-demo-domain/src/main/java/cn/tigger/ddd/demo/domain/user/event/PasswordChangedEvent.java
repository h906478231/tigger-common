package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已修改密码事件
 */
@Getter
public class PasswordChangedEvent extends DomainEvent {

    private final String userId;
    private final LocalDateTime changedAt;

    public PasswordChangedEvent(String userId, LocalDateTime changedAt) {
        super("UserAccount", userId);
        this.userId = userId;
        this.changedAt = changedAt;
    }
}
