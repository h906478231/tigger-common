package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.AccountStatus;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccountEnabledEvent extends DomainEvent {

    private final UserId userId;
    private final UserId operatorId;
    private final AccountStatus enabledResultStatus;
    private final LocalDateTime enabledAt;

    public AccountEnabledEvent(UserId userId, UserId operatorId, AccountStatus enabledResultStatus, LocalDateTime enabledAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.operatorId = operatorId;
        this.enabledResultStatus = enabledResultStatus;
        this.enabledAt = enabledAt;
    }
}