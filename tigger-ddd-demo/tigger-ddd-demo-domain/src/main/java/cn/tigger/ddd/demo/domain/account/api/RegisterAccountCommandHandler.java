package cn.tigger.ddd.demo.domain.account.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.account.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.account.command.RegisterAccountCommand;
import cn.tigger.ddd.demo.domain.account.model.EncryptedPassword;
import cn.tigger.ddd.demo.domain.account.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.account.service.UsernameUniquenessChecker;
import cn.tigger.ddd.demo.domain.account.service.VerificationTokenVerifier;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@AllArgsConstructor
public class RegisterAccountCommandHandler implements CommandHandler<RegisterAccountCommand, UserId> {

    private final UserAccountRepository userAccountRepository;
    private final UsernameUniquenessChecker usernameUniquenessChecker;
    private final VerificationTokenVerifier verificationTokenVerifier;
    private final PasswordEncryptor passwordEncryptor;

    @Override
    public UserId handle(RegisterAccountCommand command) {
        usernameUniquenessChecker.checkUnique(command.getUsername());
        verificationTokenVerifier.verify(
                command.getVerificationToken(),
                resolveVerificationTarget(command),
                CodePurpose.REGISTER
        );

        UserId userId = new UserId(UUID.randomUUID().toString());
        UserAccount account = UserAccount.create(
                userId,
                command.getUsername(),
                EncryptedPassword.fromRaw(command.getPlainPassword(), passwordEncryptor),
                command.getEmail(),
                command.getPhone()
        );
        userAccountRepository.save(account);
        return userId;
    }

    private VerificationTarget resolveVerificationTarget(RegisterAccountCommand command) {
        if (command.getEmail() != null && !command.getEmail().isEmpty()) {
            return new VerificationTarget(command.getEmail().getValue());
        }
        if (command.getPhone() != null && !command.getPhone().isEmpty()) {
            return new VerificationTarget(command.getPhone().getValue());
        }
        throw new DomainException("CONTACT_REQUIRED", "Email or phone must be provided");
    }
}