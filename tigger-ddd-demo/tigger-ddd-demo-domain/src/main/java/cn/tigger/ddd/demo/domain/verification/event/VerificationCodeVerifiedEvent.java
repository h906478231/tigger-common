package cn.tigger.ddd.demo.domain.verification.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class VerificationCodeVerifiedEvent extends DomainEvent {

    private final VerificationCodeId verificationCodeId;
    private final VerificationTarget target;
    private final CodePurpose purpose;
    private final VerificationToken verificationToken;
    private final LocalDateTime verifiedAt;

    public VerificationCodeVerifiedEvent(VerificationCodeId verificationCodeId,
                                         VerificationTarget target,
                                         CodePurpose purpose,
                                         VerificationToken verificationToken,
                                         LocalDateTime verifiedAt) {
        super("VerificationCode", verificationCodeId.getValue());
        this.verificationCodeId = verificationCodeId;
        this.target = target;
        this.purpose = purpose;
        this.verificationToken = verificationToken;
        this.verifiedAt = verifiedAt;
    }
}