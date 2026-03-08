package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.model.Username;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class LoginFailedEvent extends DomainEvent {

    private final UserId userId;
    private final Username username;
    private final int failedLoginCount;
    private final LocalDateTime occurredAt;

    public LoginFailedEvent(UserId userId, Username username, int failedLoginCount, LocalDateTime occurredAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.username = username;
        this.failedLoginCount = failedLoginCount;
        this.occurredAt = occurredAt;
    }
}