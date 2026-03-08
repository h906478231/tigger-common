package cn.tigger.ddd.demo.domain.account.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.account.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.account.command.RebindEmailCommand;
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
public class RebindEmailCommandHandler implements CommandHandler<RebindEmailCommand, Void> {

    private final UserAccountRepository userAccountRepository;
    private final VerificationTokenVerifier verificationTokenVerifier;
    private final DomainEventCollector domainEventCollector;

    @Override
    public Void handle(RebindEmailCommand command) {
        verificationTokenVerifier.verify(
                command.getVerificationToken(),
                new VerificationTarget(command.getNewEmail().getValue()),
                CodePurpose.REBIND_EMAIL
        );
        UserAccount aggregate = userAccountRepository.findById(command.getUserId());
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.rebindEmail(command.getNewEmail());
        userAccountRepository.save(aggregate);
        domainEventCollector.collect(aggregate.pullDomainEvents());
        return null;
    }
}