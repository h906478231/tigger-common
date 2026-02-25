package cn.tigger.ddd.demo.domain.user.commandhandler;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.command.ResetPasswordCommand;
import cn.tigger.ddd.demo.domain.user.model.Password;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.Username;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.user.service.VerificationTokenVerifier;
import lombok.AllArgsConstructor;

/**
 * 重置密码命令处理器
 */
@AllArgsConstructor
public class ResetPasswordCommandHandler {

    private final UserAccountRepository userAccountRepository;
    private final VerificationTokenVerifier verificationTokenVerifier;
    private final PasswordEncryptor passwordEncryptor;

    public void handle(ResetPasswordCommand command) {
        verificationTokenVerifier.verify(command.getVerificationToken(), command.getUsername(), "RESET_PASSWORD");
        UserAccount aggregate = userAccountRepository.findByUsername(new Username(command.getUsername()));
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.resetPassword(Password.fromRaw(command.getNewPassword(), passwordEncryptor));
        userAccountRepository.save(aggregate);
    }
}
