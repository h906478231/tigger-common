package cn.tigger.ddd.demo.domain.user.commandhandler;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.command.LoginCommand;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.Username;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import lombok.AllArgsConstructor;

/**
 * 登录命令处理器
 */
@AllArgsConstructor
public class LoginCommandHandler {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncryptor passwordEncryptor;

    public void handle(LoginCommand command) {
        UserAccount aggregate = userAccountRepository.findByUsername(new Username(command.getUsername()));
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.login(command.getPassword(), passwordEncryptor);
        userAccountRepository.save(aggregate);
    }
}
