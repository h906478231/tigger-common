package cn.tigger.ddd.demo.domain.user.command;

import org.springframework.stereotype.Component;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 修改个人信息命令
 */
@Getter
@AllArgsConstructor
public final class UpdateProfileCommand {

    private final String userId;
    private final String nickname;
    private final String avatar;

    /**
     * 修改个人信息命令处理器
     */
    @Component
    @AllArgsConstructor
    public static class Handler {

        private final UserAccountRepository userAccountRepository;

        /**
         * 处理命令
         *
         * @param command 命令
         */
        public void handle(UpdateProfileCommand command) {
            // 1. 加载聚合
            UserAccount aggregate = userAccountRepository.findById(new UserId(command.getUserId()));
            if (aggregate == null) {
                throw new DomainException("USER_NOT_FOUND", "User not found");
            }

            // 2. 调用聚合业务方法
            aggregate.updateProfile(command.getNickname(), command.getAvatar());

            // 3. 保存聚合
            userAccountRepository.save(aggregate);
        }
    }
}
