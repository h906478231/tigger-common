package cn.tigger.ddd.demo.domain.verification.commandhandler;

import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.command.SendVerificationCodeCommand;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.repository.VerificationCodeRepository;
import cn.tigger.ddd.demo.domain.verification.service.VerificationCodeThrottlePolicy;
import lombok.AllArgsConstructor;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.UUID;

/**
 * 发送验证码命令处理器
 */
@AllArgsConstructor
public class SendVerificationCodeCommandHandler {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final VerificationCodeRepository verificationCodeRepository;
    private final VerificationCodeThrottlePolicy verificationCodeThrottlePolicy;

    public VerificationCodeId handle(SendVerificationCodeCommand command) {
        verificationCodeThrottlePolicy.checkSendable(command.getTarget(), command.getPurpose());

        VerificationCodeId id = new VerificationCodeId(UUID.randomUUID().toString());
        VerificationCode aggregate = VerificationCode.create(
                id,
                command.getTarget(),
                randomCode(),
                command.getPurpose(),
                command.getChannel(),
                300
        );
        verificationCodeRepository.save(aggregate);
        return id;
    }

    private String randomCode() {
        int value = RANDOM.nextInt(1_000_000);
        return String.format(Locale.ROOT, "%06d", value);
    }
}
