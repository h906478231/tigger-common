package cn.tigger.ddd.demo.domain.user.commandhandler;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.command.ChangePasswordCommand;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import lombok.AllArgsConstructor;

/**
 * 修改密码命令处理器
 */
@AllArgsConstructor
public class ChangePasswordCommandHandler {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncryptor passwordEncryptor;

    public void handle(ChangePasswordCommand command) {
        UserAccount aggregate = userAccountRepository.findById(new UserId(command.getUserId()));
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.changePassword(command.getOldPassword(), command.getNewPassword(), passwordEncryptor);
        userAccountRepository.save(aggregate);
    }
}
