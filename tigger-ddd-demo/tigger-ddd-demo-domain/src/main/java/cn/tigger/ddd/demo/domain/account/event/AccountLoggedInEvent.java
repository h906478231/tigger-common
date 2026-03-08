package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.model.Username;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccountLoggedInEvent extends DomainEvent {

    private final UserId userId;
    private final Username username;
    private final LocalDateTime loggedInAt;

    public AccountLoggedInEvent(UserId userId, Username username, LocalDateTime loggedInAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.username = username;
        this.loggedInAt = loggedInAt;
    }
}