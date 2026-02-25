package cn.tigger.ddd.demo.domain.verification.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 验证码已过期事件
 */
@Getter
public class VerificationCodeExpiredEvent extends DomainEvent {

    private final String codeId;
    private final LocalDateTime expiredAt;

    public VerificationCodeExpiredEvent(String codeId, LocalDateTime expiredAt) {
        super("VerificationCode", codeId);
        this.codeId = codeId;
        this.expiredAt = expiredAt;
    }
}
