package cn.tigger.ddd.demo.domain.user.command;

import org.springframework.stereotype.Component;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 修改密码命令
 */
@Getter
@AllArgsConstructor
public final class ChangePasswordCommand {

    private final String userId;
    private final String oldPassword;
    private final String newPassword;

    /**
     * 修改密码命令处理器
     */
    @Component
    @AllArgsConstructor
    public static class Handler {

        private final UserAccountRepository userAccountRepository;
        private final PasswordEncryptor passwordEncryptor;

        /**
         * 处理命令
         *
         * @param command 命令
         */
        public void handle(ChangePasswordCommand command) {
            // 1. 加载聚合
            UserAccount aggregate = userAccountRepository.findById(new UserId(command.getUserId()));
            if (aggregate == null) {
                throw new DomainException("USER_NOT_FOUND", "User not found");
            }

            // 2. 调用聚合业务方法
            aggregate.changePassword(command.getOldPassword(), command.getNewPassword(), passwordEncryptor);

            // 3. 保存聚合
            userAccountRepository.save(aggregate);
        }
    }
}
