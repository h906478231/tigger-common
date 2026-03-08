package cn.tigger.ddd.demo.domain.account.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.account.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.account.command.LogoutCommand;
import cn.tigger.ddd.demo.domain.account.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.account.service.SessionStateChecker;
import cn.tigger.ddd.demo.domain.shared.DomainEventCollector;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class LogoutCommandHandler implements CommandHandler<LogoutCommand, Void> {

    private final UserAccountRepository userAccountRepository;
    private final SessionStateChecker sessionStateChecker;
    private final DomainEventCollector domainEventCollector;

    @Override
    public Void handle(LogoutCommand command) {
        sessionStateChecker.checkActive(command.getUserId());
        UserAccount aggregate = userAccountRepository.findById(command.getUserId());
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.logout();
        userAccountRepository.save(aggregate);
        domainEventCollector.collect(aggregate.pullDomainEvents());
        return null;
    }
}