package cn.tigger.ddd.demo.domain.verification.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationChannel;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class VerificationCodeSentEvent extends DomainEvent {

    private final VerificationCodeId verificationCodeId;
    private final VerificationTarget target;
    private final CodePurpose purpose;
    private final VerificationChannel channel;
    private final LocalDateTime expireAt;
    private final LocalDateTime createdAt;

    public VerificationCodeSentEvent(VerificationCodeId verificationCodeId,
                                     VerificationTarget target,
                                     CodePurpose purpose,
                                     VerificationChannel channel,
                                     LocalDateTime expireAt,
                                     LocalDateTime createdAt) {
        super("VerificationCode", verificationCodeId.getValue());
        this.verificationCodeId = verificationCodeId;
        this.target = target;
        this.purpose = purpose;
        this.channel = channel;
        this.expireAt = expireAt;
        this.createdAt = createdAt;
    }
}