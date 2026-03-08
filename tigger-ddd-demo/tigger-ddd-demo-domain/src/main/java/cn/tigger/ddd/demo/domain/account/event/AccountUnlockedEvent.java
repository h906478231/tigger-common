package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccountUnlockedEvent extends DomainEvent {

    private final UserId userId;
    private final UserId operatorId;
    private final LocalDateTime unlockedAt;

    public AccountUnlockedEvent(UserId userId, UserId operatorId, LocalDateTime unlockedAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.operatorId = operatorId;
        this.unlockedAt = unlockedAt;
    }
}