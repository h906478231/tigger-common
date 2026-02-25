package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已换绑手机号事件
 */
@Getter
public class PhoneReboundEvent extends DomainEvent {

    private final String userId;
    private final String oldPhone;
    private final String newPhone;
    private final LocalDateTime reboundAt;

    public PhoneReboundEvent(String userId, String oldPhone, String newPhone,
                        LocalDateTime reboundAt) {
        super("UserAccount", userId);
        this.userId = userId;
        this.oldPhone = oldPhone;
        this.newPhone = newPhone;
        this.reboundAt = reboundAt;
    }
}
