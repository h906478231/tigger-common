package cn.tigger.ddd.demo.domain.user.commandhandler;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.command.EnableAccountCommand;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import lombok.AllArgsConstructor;

/**
 * 启用账号命令处理器
 */
@AllArgsConstructor
public class EnableAccountCommandHandler {

    private final UserAccountRepository userAccountRepository;

    public void handle(EnableAccountCommand command) {
        UserAccount aggregate = userAccountRepository.findById(new UserId(command.getTargetUserId()));
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.enable(command.getOperatorId());
        userAccountRepository.save(aggregate);
    }
}
