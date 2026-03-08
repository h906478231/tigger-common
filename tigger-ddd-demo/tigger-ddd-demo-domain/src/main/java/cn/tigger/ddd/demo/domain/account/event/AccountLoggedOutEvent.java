package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccountLoggedOutEvent extends DomainEvent {

    private final UserId userId;
    private final LocalDateTime loggedOutAt;

    public AccountLoggedOutEvent(UserId userId, LocalDateTime loggedOutAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.loggedOutAt = loggedOutAt;
    }
}