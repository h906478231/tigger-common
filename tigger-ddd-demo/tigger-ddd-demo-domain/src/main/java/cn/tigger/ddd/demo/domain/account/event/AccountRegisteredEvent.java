package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.model.Username;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccountRegisteredEvent extends DomainEvent {

    private final UserId userId;
    private final Username username;
    private final Email email;
    private final Phone phone;
    private final LocalDateTime registeredAt;

    public AccountRegisteredEvent(UserId userId, Username username, Email email, Phone phone, LocalDateTime registeredAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.registeredAt = registeredAt;
    }
}