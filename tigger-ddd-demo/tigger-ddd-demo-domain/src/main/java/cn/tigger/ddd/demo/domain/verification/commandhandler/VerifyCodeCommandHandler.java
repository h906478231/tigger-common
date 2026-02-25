package cn.tigger.ddd.demo.domain.verification.commandhandler;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.command.VerifyCodeCommand;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import cn.tigger.ddd.demo.domain.verification.repository.VerificationCodeRepository;
import lombok.AllArgsConstructor;

/**
 * 校验验证码命令处理器
 */
@AllArgsConstructor
public class VerifyCodeCommandHandler {

    private final VerificationCodeRepository verificationCodeRepository;

    public VerificationToken handle(VerifyCodeCommand command) {
        VerificationCode aggregate = verificationCodeRepository
                .findLatestByTargetAndPurpose(command.getTarget(), command.getPurpose())
                .orElseThrow(() -> new DomainException("CODE_NOT_FOUND", "Verification code not found"));

        VerificationToken token = aggregate.verify(command.getCode());
        verificationCodeRepository.save(aggregate);
        return token;
    }
}
