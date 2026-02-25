package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已登录事件
 */
@Getter
public class AccountLoggedInEvent extends DomainEvent {

    private final String userId;
    private final LocalDateTime loginAt;

    public AccountLoggedInEvent(String userId, LocalDateTime loginAt) {
        super("UserAccount", userId);
        this.userId = userId;
        this.loginAt = loginAt;
    }
}
