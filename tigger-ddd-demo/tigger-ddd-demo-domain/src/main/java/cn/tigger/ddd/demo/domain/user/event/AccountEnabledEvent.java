package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已启用账号事件
 * <p>resultStatus 为 "ACTIVE" 或 "LOCKED"，取决于启用时锁定是否已过期</p>
 */
@Getter
public class AccountEnabledEvent extends DomainEvent {

    private final String userId;
    private final String enabledBy;
    private final String resultStatus;
    private final LocalDateTime enabledAt;

    public AccountEnabledEvent(String userId, String enabledBy, String resultStatus,
                          LocalDateTime enabledAt) {
        super("UserAccount", userId);
        this.userId = userId;
        this.enabledBy = enabledBy;
        this.resultStatus = resultStatus;
        this.enabledAt = enabledAt;
    }
}
