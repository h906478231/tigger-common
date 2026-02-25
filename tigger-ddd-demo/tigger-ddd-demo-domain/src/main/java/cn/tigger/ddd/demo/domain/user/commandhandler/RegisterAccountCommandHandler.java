package cn.tigger.ddd.demo.domain.user.commandhandler;

import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.command.RegisterAccountCommand;
import cn.tigger.ddd.demo.domain.user.model.Email;
import cn.tigger.ddd.demo.domain.user.model.Password;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.Phone;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.model.Username;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.user.service.UsernameUniquenessChecker;
import cn.tigger.ddd.demo.domain.user.service.VerificationTokenVerifier;
import lombok.AllArgsConstructor;

import java.util.UUID;

/**
 * 注册账号命令处理器
 */
@AllArgsConstructor
public class RegisterAccountCommandHandler {

    private final UserAccountRepository userAccountRepository;
    private final UsernameUniquenessChecker usernameUniquenessChecker;
    private final VerificationTokenVerifier verificationTokenVerifier;
    private final PasswordEncryptor passwordEncryptor;

    public UserId handle(RegisterAccountCommand command) {
        Username username = new Username(command.getUsername());
        usernameUniquenessChecker.checkUnique(username);

        String target = command.getEmail() != null && !command.getEmail().trim().isEmpty()
                ? command.getEmail() : command.getPhone();
        verificationTokenVerifier.verify(command.getVerificationToken(), target, "REGISTER");

        UserId userId = new UserId(UUID.randomUUID().toString());
        UserAccount aggregate = UserAccount.create(
                userId,
                username,
                Password.fromRaw(command.getPassword(), passwordEncryptor),
                command.getEmail() == null || command.getEmail().trim().isEmpty() ? Email.empty() : Email.of(command.getEmail()),
                command.getPhone() == null || command.getPhone().trim().isEmpty() ? Phone.empty() : Phone.of(command.getPhone())
        );
        userAccountRepository.save(aggregate);
        return userId;
    }
}
