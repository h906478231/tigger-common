package cn.tigger.ddd.demo.domain.account.api;

import cn.tigger.ddd.demo.domain.api.CommandHandler;
import cn.tigger.ddd.demo.domain.account.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.account.command.EnableAccountCommand;
import cn.tigger.ddd.demo.domain.account.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.account.service.AdminPermissionChecker;
import cn.tigger.ddd.demo.domain.shared.DomainEventCollector;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class EnableAccountCommandHandler implements CommandHandler<EnableAccountCommand, Void> {

    private final UserAccountRepository userAccountRepository;
    private final AdminPermissionChecker adminPermissionChecker;
    private final DomainEventCollector domainEventCollector;

    @Override
    public Void handle(EnableAccountCommand command) {
        adminPermissionChecker.check(command.getOperatorId());
        UserAccount aggregate = userAccountRepository.findById(command.getTargetUserId());
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.enable(command.getOperatorId());
        userAccountRepository.save(aggregate);
        domainEventCollector.collect(aggregate.pullDomainEvents());
        return null;
    }
}