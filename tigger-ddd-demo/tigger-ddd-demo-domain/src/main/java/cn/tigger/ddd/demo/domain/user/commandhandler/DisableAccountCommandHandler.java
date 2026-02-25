package cn.tigger.ddd.demo.domain.user.commandhandler;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.command.DisableAccountCommand;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import lombok.AllArgsConstructor;

/**
 * 禁用账号命令处理器
 */
@AllArgsConstructor
public class DisableAccountCommandHandler {

    private final UserAccountRepository userAccountRepository;

    public void handle(DisableAccountCommand command) {
        UserAccount aggregate = userAccountRepository.findById(new UserId(command.getTargetUserId()));
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.disable(command.getOperatorId(), command.getReason());
        userAccountRepository.save(aggregate);
    }
}
