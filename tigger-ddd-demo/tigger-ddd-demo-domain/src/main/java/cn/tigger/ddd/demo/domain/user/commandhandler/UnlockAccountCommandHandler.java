package cn.tigger.ddd.demo.domain.user.commandhandler;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.command.UnlockAccountCommand;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import lombok.AllArgsConstructor;

/**
 * 解锁账号命令处理器
 */
@AllArgsConstructor
public class UnlockAccountCommandHandler {

    private final UserAccountRepository userAccountRepository;

    public void handle(UnlockAccountCommand command) {
        UserAccount aggregate = userAccountRepository.findById(new UserId(command.getUserId()));
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.unlock(command.getOperatorId());
        userAccountRepository.save(aggregate);
    }
}
