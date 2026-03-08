package cn.tigger.ddd.demo.domain.account.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.account.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.account.command.ResetPasswordCommand;
import cn.tigger.ddd.demo.domain.account.model.EncryptedPassword;
import cn.tigger.ddd.demo.domain.account.model.PasswordEncryptor;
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
public class ResetPasswordCommandHandler implements CommandHandler<ResetPasswordCommand, Void> {

    private final UserAccountRepository userAccountRepository;
    private final VerificationTokenVerifier verificationTokenVerifier;
    private final PasswordEncryptor passwordEncryptor;
    private final DomainEventCollector domainEventCollector;

    @Override
    public Void handle(ResetPasswordCommand command) {
        verificationTokenVerifier.verify(
                command.getVerificationToken(),
                new VerificationTarget(command.getUsername().getValue()),
                CodePurpose.RESET_PASSWORD
        );
        UserAccount aggregate = userAccountRepository.findByUsername(command.getUsername());
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.resetPassword(EncryptedPassword.fromRaw(command.getNewPlainPassword(), passwordEncryptor));
        userAccountRepository.save(aggregate);
        domainEventCollector.collect(aggregate.pullDomainEvents());
        return null;
    }
}