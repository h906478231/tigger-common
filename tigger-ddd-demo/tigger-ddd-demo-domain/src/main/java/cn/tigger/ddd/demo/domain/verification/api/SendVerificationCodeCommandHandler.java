package cn.tigger.ddd.demo.domain.verification.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.shared.DomainEventCollector;
import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCodeFactory;
import cn.tigger.ddd.demo.domain.verification.command.SendVerificationCodeCommand;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.repository.VerificationCodeRepository;
import cn.tigger.ddd.demo.domain.verification.service.VerificationCodeThrottleChecker;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class SendVerificationCodeCommandHandler implements CommandHandler<SendVerificationCodeCommand, VerificationCodeId> {

    private final VerificationCodeRepository verificationCodeRepository;
    private final VerificationCodeThrottleChecker verificationCodeThrottleChecker;
    private final VerificationCodeFactory verificationCodeFactory;
    private final DomainEventCollector domainEventCollector;

    @Override
    public VerificationCodeId handle(SendVerificationCodeCommand command) {
        verificationCodeThrottleChecker.checkSendable(command.getTarget(), command.getPurpose());
        VerificationCode aggregate = verificationCodeFactory.create(
                command.getTarget(),
                command.getPurpose(),
                command.getChannel()
        );
        verificationCodeRepository.save(aggregate);
        domainEventCollector.collect(aggregate.pullDomainEvents());
        return aggregate.getId();
    }
}