package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class PasswordChangedEvent extends DomainEvent {

    private final UserId userId;
    private final LocalDateTime changedAt;

    public PasswordChangedEvent(UserId userId, LocalDateTime changedAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.changedAt = changedAt;
    }
}