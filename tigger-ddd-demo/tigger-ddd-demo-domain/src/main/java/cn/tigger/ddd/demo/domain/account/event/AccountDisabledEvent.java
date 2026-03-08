package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccountDisabledEvent extends DomainEvent {

    private final UserId userId;
    private final String reason;
    private final UserId operatorId;
    private final LocalDateTime disabledAt;

    public AccountDisabledEvent(UserId userId, String reason, UserId operatorId, LocalDateTime disabledAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.reason = reason;
        this.operatorId = operatorId;
        this.disabledAt = disabledAt;
    }
}