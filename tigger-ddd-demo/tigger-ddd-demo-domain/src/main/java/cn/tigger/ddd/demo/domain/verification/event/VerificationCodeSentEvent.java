package cn.tigger.ddd.demo.domain.verification.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 验证码已发送事件
 */
@Getter
public class VerificationCodeSentEvent extends DomainEvent {

    private final String codeId;
    private final String target;
    private final String purpose;
    private final String channel;
    private final LocalDateTime expireAt;

    public VerificationCodeSentEvent(String codeId, String target, String purpose,
                                String channel, LocalDateTime expireAt) {
        super("VerificationCode", codeId);
        this.codeId = codeId;
        this.target = target;
        this.purpose = purpose;
        this.channel = channel;
        this.expireAt = expireAt;
    }
}
