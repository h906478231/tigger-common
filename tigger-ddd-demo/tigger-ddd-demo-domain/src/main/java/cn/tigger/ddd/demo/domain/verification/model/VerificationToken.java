package cn.tigger.ddd.demo.domain.verification.model;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class VerificationToken {

    private final VerificationTokenValue token;
    private final VerificationTarget target;
    private final CodePurpose purpose;
    private final LocalDateTime expireAt;

    public VerificationToken(VerificationTarget target, CodePurpose purpose, int expireMinutes) {
        this.token = new VerificationTokenValue(UUID.randomUUID().toString());
        this.target = target;
        this.purpose = purpose;
        this.expireAt = LocalDateTime.now().plusMinutes(expireMinutes);
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expireAt);
    }
}