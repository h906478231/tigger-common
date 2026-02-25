package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已登出事件
 */
@Getter
public class AccountLoggedOutEvent extends DomainEvent {

    private final String userId;
    private final LocalDateTime loggedOutAt;

    public AccountLoggedOutEvent(String userId, LocalDateTime loggedOutAt) {
        super("UserAccount", userId);
        this.userId = userId;
        this.loggedOutAt = loggedOutAt;
    }
}
