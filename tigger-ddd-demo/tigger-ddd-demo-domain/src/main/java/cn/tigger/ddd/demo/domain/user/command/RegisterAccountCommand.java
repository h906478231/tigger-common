package cn.tigger.ddd.demo.domain.user.command;

import org.springframework.stereotype.Component;

import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.Email;
import cn.tigger.ddd.demo.domain.user.model.Password;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.Phone;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.model.Username;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.user.service.UsernameUniquenessChecker;
import cn.tigger.ddd.demo.domain.user.service.VerificationTokenVerifier;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * 注册账号命令
 */
@Getter
@AllArgsConstructor
public final class RegisterAccountCommand {

    private final String username;
    private final String password;
    private final String email;
    private final String phone;
    private final String verificationToken;

    /**
     * 注册账号命令处理器
     */
    @Component
    @AllArgsConstructor
    public static class Handler {

        private final UserAccountRepository userAccountRepository;
        private final UsernameUniquenessChecker usernameUniquenessChecker;
        private final VerificationTokenVerifier verificationTokenVerifier;
        private final PasswordEncryptor passwordEncryptor;

        /**
         * 处理命令
         *
         * @return 用户ID
         */
        public UserId handle(RegisterAccountCommand command) {
            // 1. 前置校验
            Username username = new Username(command.getUsername());
            usernameUniquenessChecker.checkUnique(username);

            String target = command.getEmail() != null && !command.getEmail().trim().isEmpty()
                    ? command.getEmail() : command.getPhone();
            verificationTokenVerifier.verify(command.getVerificationToken(), target, "REGISTER");

            // 2. 创建聚合
            UserId userId = new UserId(UUID.randomUUID().toString());
            UserAccount account = UserAccount.create(
                    userId,
                    username,
                    Password.fromRaw(command.getPassword(), passwordEncryptor),
                    command.getEmail() == null || command.getEmail().trim().isEmpty() ? Email.empty() : Email.of(command.getEmail()),
                    command.getPhone() == null || command.getPhone().trim().isEmpty() ? Phone.empty() : Phone.of(command.getPhone())
            );

            // 3. 保存聚合
            userAccountRepository.save(account);

            // 4. 返回聚合ID
            return userId;
        }
    }
}
