package cn.tigger.ddd.demo.domain.user.command;

import org.springframework.stereotype.Component;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.Password;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.Username;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.user.service.VerificationTokenVerifier;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 重置密码命令
 */
@Getter
@AllArgsConstructor
public final class ResetPasswordCommand {

    private final String username;
    private final String newPassword;
    private final String verificationToken;

    /**
     * 重置密码命令处理器
     */
    @Component
    @AllArgsConstructor
    public static class Handler {

        private final UserAccountRepository userAccountRepository;
        private final VerificationTokenVerifier verificationTokenVerifier;
        private final PasswordEncryptor passwordEncryptor;

        /**
         * 处理命令
         *
         * @param command 命令
         */
        public void handle(ResetPasswordCommand command) {
            // 1. 前置校验
            verificationTokenVerifier.verify(command.getVerificationToken(), command.getUsername(), "RESET_PASSWORD");

            // 2. 加载聚合
            UserAccount aggregate = userAccountRepository.findByUsername(new Username(command.getUsername()));
            if (aggregate == null) {
                throw new DomainException("USER_NOT_FOUND", "User not found");
            }

            // 3. 调用聚合业务方法
            aggregate.resetPassword(Password.fromRaw(command.getNewPassword(), passwordEncryptor));

            // 4. 保存聚合
            userAccountRepository.save(aggregate);
        }
    }
}
