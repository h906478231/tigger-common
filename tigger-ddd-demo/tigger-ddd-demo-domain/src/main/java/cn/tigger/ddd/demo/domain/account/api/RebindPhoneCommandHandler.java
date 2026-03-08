package cn.tigger.ddd.demo.domain.account.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.account.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.account.command.RebindPhoneCommand;
import cn.tigger.ddd.demo.domain.account.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.account.service.VerificationTokenVerifier;
import cn.tigger.ddd.demo.domain.shared.DomainEventCollector;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class RebindPhoneCommandHandler implements CommandHandler<RebindPhoneCommand, Void> {

    private final UserAccountRepository userAccountRepository;
    private final VerificationTokenVerifier verificationTokenVerifier;
    private final DomainEventCollector domainEventCollector;

    @Override
    public Void handle(RebindPhoneCommand command) {
        verificationTokenVerifier.verify(
                command.getVerificationToken(),
                new VerificationTarget(command.getNewPhone().getValue()),
                CodePurpose.REBIND_PHONE
        );
        UserAccount aggregate = userAccountRepository.findById(command.getUserId());
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.rebindPhone(command.getNewPhone());
        userAccountRepository.save(aggregate);
        domainEventCollector.collect(aggregate.pullDomainEvents());
        return null;
    }
}