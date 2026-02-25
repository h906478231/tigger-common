package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已注册账号事件
 */
@Getter
public class AccountRegisteredEvent extends DomainEvent {

    private final String userId;
    private final String username;
    private final String email;
    private final String phone;
    private final LocalDateTime registeredAt;

    public AccountRegisteredEvent(String userId, String username, String email,
                             String phone, LocalDateTime registeredAt) {
        super("UserAccount", userId);
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.registeredAt = registeredAt;
    }
}
