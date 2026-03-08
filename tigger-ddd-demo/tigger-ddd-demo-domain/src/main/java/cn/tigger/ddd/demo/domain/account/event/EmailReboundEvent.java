package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class EmailReboundEvent extends DomainEvent {

    private final UserId userId;
    private final Email newEmail;
    private final LocalDateTime reboundAt;

    public EmailReboundEvent(UserId userId, Email newEmail, LocalDateTime reboundAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.newEmail = newEmail;
        this.reboundAt = reboundAt;
    }
}