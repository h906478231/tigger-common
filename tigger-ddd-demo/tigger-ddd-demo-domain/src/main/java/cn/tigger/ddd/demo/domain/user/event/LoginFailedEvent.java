package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 登录失败已记录事件
 */
@Getter
public class LoginFailedEvent extends DomainEvent {

    private final String userId;
    private final LocalDateTime failedAt;
    private final int currentFailedCount;

    public LoginFailedEvent(String userId, LocalDateTime failedAt, int currentFailedCount) {
        super("UserAccount", userId);
        this.userId = userId;
        this.failedAt = failedAt;
        this.currentFailedCount = currentFailedCount;
    }
}
