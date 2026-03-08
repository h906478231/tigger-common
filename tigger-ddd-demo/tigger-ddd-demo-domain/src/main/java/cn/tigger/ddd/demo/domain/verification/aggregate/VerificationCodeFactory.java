package cn.tigger.ddd.demo.domain.verification.aggregate;

import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationChannel;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeValue;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.UUID;

@Component
public class VerificationCodeFactory {

    private static final int EXPIRE_SECONDS = 300;
    private static final SecureRandom RANDOM = new SecureRandom();

    public VerificationCode create(VerificationTarget target, CodePurpose purpose, VerificationChannel channel) {
        VerificationCodeId id = new VerificationCodeId(UUID.randomUUID().toString());
        return VerificationCode.create(id, target, randomCode(), purpose, channel, EXPIRE_SECONDS);
    }

    private VerificationCodeValue randomCode() {
        int value = RANDOM.nextInt(1000000);
        return new VerificationCodeValue(String.format(Locale.ROOT, "%06d", value));
    }
}