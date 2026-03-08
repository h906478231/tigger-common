package cn.tigger.ddd.demo.domain.verification.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.command.SendVerificationCodeCommand;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeValue;
import cn.tigger.ddd.demo.domain.verification.repository.VerificationCodeRepository;
import cn.tigger.ddd.demo.domain.verification.service.VerificationCodeThrottleChecker;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.UUID;

@Component
@AllArgsConstructor
public class SendVerificationCodeCommandHandler implements CommandHandler<SendVerificationCodeCommand, VerificationCodeId> {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final VerificationCodeRepository verificationCodeRepository;
    private final VerificationCodeThrottleChecker verificationCodeThrottleChecker;

    @Override
    public VerificationCodeId handle(SendVerificationCodeCommand command) {
        verificationCodeThrottleChecker.checkSendable(command.getTarget(), command.getPurpose());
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

    private VerificationCodeValue randomCode() {
        int value = RANDOM.nextInt(1000000);
        return new VerificationCodeValue(String.format(Locale.ROOT, "%06d", value));
    }
}
