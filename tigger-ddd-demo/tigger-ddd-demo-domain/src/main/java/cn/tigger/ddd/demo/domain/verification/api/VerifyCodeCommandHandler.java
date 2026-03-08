package cn.tigger.ddd.demo.domain.verification.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.shared.DomainEventCollector;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.command.VerifyCodeCommand;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import cn.tigger.ddd.demo.domain.verification.repository.VerificationCodeRepository;
import cn.tigger.ddd.demo.domain.verification.service.VerificationTokenIssuer;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class VerifyCodeCommandHandler implements CommandHandler<VerifyCodeCommand, VerificationToken> {

    private final VerificationCodeRepository verificationCodeRepository;
    private final VerificationTokenIssuer verificationTokenIssuer;
    private final DomainEventCollector domainEventCollector;

    @Override
    public VerificationToken handle(VerifyCodeCommand command) {
        VerificationCode aggregate = verificationCodeRepository
                .findLatestByTargetAndPurpose(command.getTarget(), command.getPurpose())
                .orElseThrow(() -> new DomainException("CODE_NOT_FOUND", "Verification code not found"));
        VerificationToken token = aggregate.verify(command.getCode(), verificationTokenIssuer);
        verificationCodeRepository.save(aggregate);
        domainEventCollector.collect(aggregate.pullDomainEvents());
        return token;
    }
}