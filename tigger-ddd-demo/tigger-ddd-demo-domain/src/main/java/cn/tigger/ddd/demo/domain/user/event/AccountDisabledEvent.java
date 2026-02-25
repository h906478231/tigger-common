package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已禁用账号事件
 */
@Getter
public class AccountDisabledEvent extends DomainEvent {

    private final String userId;
    private final String disabledBy;
    private final String reason;
    private final String previousStatus;
    private final LocalDateTime disabledAt;

    public AccountDisabledEvent(String userId, String disabledBy, String reason,
                           String previousStatus, LocalDateTime disabledAt) {
        super("UserAccount", userId);
        this.userId = userId;
        this.disabledBy = disabledBy;
        this.reason = reason;
        this.previousStatus = previousStatus;
        this.disabledAt = disabledAt;
    }
}
