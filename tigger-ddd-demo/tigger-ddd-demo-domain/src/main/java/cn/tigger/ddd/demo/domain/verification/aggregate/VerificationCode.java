package cn.tigger.ddd.demo.domain.verification.aggregate;

import cn.tigger.ddd.demo.domain.shared.AggregateRoot;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeExpiredEvent;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeSentEvent;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeVerifiedEvent;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationChannel;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeStatus;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeValue;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import cn.tigger.ddd.demo.domain.verification.service.VerificationTokenIssuer;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class VerificationCode extends AggregateRoot<VerificationCodeId> {

    private VerificationTarget target;
    private VerificationCodeValue code;
    private CodePurpose purpose;
    private VerificationChannel channel;
    private VerificationCodeStatus status;
    private VerificationToken verificationToken;
    private LocalDateTime expireAt;
    private LocalDateTime createdAt;
    private LocalDateTime verifiedAt;

    private VerificationCode() {
    }

    public static VerificationCode create(VerificationCodeId id, VerificationTarget target, VerificationCodeValue code,
                                          CodePurpose purpose, VerificationChannel channel, int expireSeconds) {
        VerificationCode aggregate = new VerificationCode();
        aggregate.setId(id);
        aggregate.target = target;
        aggregate.code = code;
        aggregate.purpose = purpose;
        aggregate.channel = channel;
        aggregate.status = VerificationCodeStatus.PENDING;
        aggregate.createdAt = LocalDateTime.now();
        aggregate.expireAt = aggregate.createdAt.plusSeconds(expireSeconds);
        aggregate.registerEvent(new VerificationCodeSentEvent(
                id,
                target,
                purpose,
                channel,
                aggregate.expireAt,
                aggregate.createdAt
        ));
        return aggregate;
    }

    public VerificationToken verify(VerificationCodeValue inputCode, VerificationTokenIssuer verificationTokenIssuer) {
        if (this.status != VerificationCodeStatus.PENDING) {
            throw new DomainException("CODE_NOT_PENDING", "Verification code is not pending");
        }
        if (LocalDateTime.now().isAfter(this.expireAt)) {
            this.status = VerificationCodeStatus.EXPIRED;
            registerEvent(new VerificationCodeExpiredEvent(getId(), this.target, this.purpose, LocalDateTime.now()));
            throw new DomainException("CODE_EXPIRED", "Verification code is expired");
        }
        if (!this.code.equals(inputCode)) {
            throw new DomainException("CODE_MISMATCH", "Verification code does not match");
        }

        this.status = VerificationCodeStatus.VERIFIED;
        this.verifiedAt = LocalDateTime.now();
        this.verificationToken = verificationTokenIssuer.issue(this.target, this.purpose);
        registerEvent(new VerificationCodeVerifiedEvent(
                getId(),
                this.target,
                this.purpose,
                this.verificationToken,
                this.verifiedAt
        ));
        return this.verificationToken;
    }

    public void markExpired() {
        if (this.status == VerificationCodeStatus.PENDING) {
            this.status = VerificationCodeStatus.EXPIRED;
            registerEvent(new VerificationCodeExpiredEvent(getId(), this.target, this.purpose, LocalDateTime.now()));
        }
    }
}