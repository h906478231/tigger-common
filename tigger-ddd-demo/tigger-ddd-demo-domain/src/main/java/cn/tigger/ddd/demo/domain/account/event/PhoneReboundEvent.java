package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class PhoneReboundEvent extends DomainEvent {

    private final UserId userId;
    private final Phone newPhone;
    private final LocalDateTime reboundAt;

    public PhoneReboundEvent(UserId userId, Phone newPhone, LocalDateTime reboundAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.newPhone = newPhone;
        this.reboundAt = reboundAt;
    }
}