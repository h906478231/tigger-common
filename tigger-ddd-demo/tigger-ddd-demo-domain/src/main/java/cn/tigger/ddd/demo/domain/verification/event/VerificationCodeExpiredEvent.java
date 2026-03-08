package cn.tigger.ddd.demo.domain.verification.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class VerificationCodeExpiredEvent extends DomainEvent {

    private final VerificationCodeId verificationCodeId;
    private final VerificationTarget target;
    private final CodePurpose purpose;
    private final LocalDateTime expiredAt;

    public VerificationCodeExpiredEvent(VerificationCodeId verificationCodeId,
                                        VerificationTarget target,
                                        CodePurpose purpose,
                                        LocalDateTime expiredAt) {
        super("VerificationCode", verificationCodeId.getValue());
        this.verificationCodeId = verificationCodeId;
        this.target = target;
        this.purpose = purpose;
        this.expiredAt = expiredAt;
    }
}