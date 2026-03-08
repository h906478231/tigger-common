package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class PasswordResetEvent extends DomainEvent {

    private final UserId userId;
    private final LocalDateTime resetAt;

    public PasswordResetEvent(UserId userId, LocalDateTime resetAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.resetAt = resetAt;
    }
}