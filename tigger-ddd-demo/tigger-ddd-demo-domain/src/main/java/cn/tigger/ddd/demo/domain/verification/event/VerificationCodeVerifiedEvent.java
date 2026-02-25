package cn.tigger.ddd.demo.domain.verification.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

/**
 * 验证码已验证事件
 */
@Getter
public class VerificationCodeVerifiedEvent extends DomainEvent {

    private final String codeId;
    private final String target;
    private final String purpose;
    private final String verificationToken;

    public VerificationCodeVerifiedEvent(String codeId, String target, String purpose,
                                    String verificationToken) {
        super("VerificationCode", codeId);
        this.codeId = codeId;
        this.target = target;
        this.purpose = purpose;
        this.verificationToken = verificationToken;
    }
}
