package cn.tigger.ddd.demo.domain.user.commandhandler;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.command.LockAccountCommand;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import lombok.AllArgsConstructor;

/**
 * 锁定账号命令处理器
 */
@AllArgsConstructor
public class LockAccountCommandHandler {

    private final UserAccountRepository userAccountRepository;

    public void handle(LockAccountCommand command) {
        UserAccount aggregate = userAccountRepository.findById(new UserId(command.getUserId()));
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.lockBySystem();
        userAccountRepository.save(aggregate);
    }
}
