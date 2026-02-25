package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已换绑邮箱事件
 */
@Getter
public class EmailReboundEvent extends DomainEvent {

    private final String userId;
    private final String oldEmail;
    private final String newEmail;
    private final LocalDateTime reboundAt;

    public EmailReboundEvent(String userId, String oldEmail, String newEmail,
                        LocalDateTime reboundAt) {
        super("UserAccount", userId);
        this.userId = userId;
        this.oldEmail = oldEmail;
        this.newEmail = newEmail;
        this.reboundAt = reboundAt;
    }
}
