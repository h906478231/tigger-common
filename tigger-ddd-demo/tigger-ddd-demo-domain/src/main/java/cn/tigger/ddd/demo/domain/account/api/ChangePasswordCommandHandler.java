package cn.tigger.ddd.demo.domain.account.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.account.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.account.command.ChangePasswordCommand;
import cn.tigger.ddd.demo.domain.account.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.account.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.shared.DomainEventCollector;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class ChangePasswordCommandHandler implements CommandHandler<ChangePasswordCommand, Void> {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncryptor passwordEncryptor;
    private final DomainEventCollector domainEventCollector;

    @Override
    public Void handle(ChangePasswordCommand command) {
        UserAccount aggregate = userAccountRepository.findById(command.getUserId());
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.changePassword(command.getOldPlainPassword(), command.getNewPlainPassword(), passwordEncryptor);
        userAccountRepository.save(aggregate);
        domainEventCollector.collect(aggregate.pullDomainEvents());
        return null;
    }
}