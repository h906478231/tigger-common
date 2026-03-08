package cn.tigger.ddd.demo.domain.account.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.account.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.account.command.LoginCommand;
import cn.tigger.ddd.demo.domain.account.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.account.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.shared.DomainEventCollector;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class LoginCommandHandler implements CommandHandler<LoginCommand, LoginCommandResult> {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncryptor passwordEncryptor;
    private final DomainEventCollector domainEventCollector;

    @Override
    public LoginCommandResult handle(LoginCommand command) {
        UserAccount aggregate = userAccountRepository.findByUsername(command.getUsername());
        if (aggregate == null) {
            return LoginCommandResult.failure(null, null, null, "User not found");
        }

        try {
            aggregate.login(command.getPlainPassword(), passwordEncryptor);
            userAccountRepository.save(aggregate);
            domainEventCollector.collect(aggregate.pullDomainEvents());
            return LoginCommandResult.success(
                    aggregate.getId().getValue(),
                    aggregate.getAccountStatus().name(),
                    aggregate.getLockedUntil(),
                    "OK"
            );
        } catch (DomainException ex) {
            if ("INVALID_PASSWORD".equals(ex.getCode())) {
                userAccountRepository.save(aggregate);
                domainEventCollector.collect(aggregate.pullDomainEvents());
                return LoginCommandResult.failure(
                        aggregate.getId().getValue(),
                        aggregate.getAccountStatus().name(),
                        aggregate.getLockedUntil(),
                        ex.getMessage()
                );
            }
            if ("ACCOUNT_LOCKED".equals(ex.getCode()) || "ACCOUNT_DISABLED".equals(ex.getCode())) {
                return LoginCommandResult.failure(
                        aggregate.getId().getValue(),
                        aggregate.getAccountStatus().name(),
                        aggregate.getLockedUntil(),
                        ex.getMessage()
                );
            }
            throw ex;
        }
    }
}