package cn.tigger.ddd.demo.domain.user.command;

import org.springframework.stereotype.Component;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 禁用账号命令
 */
@Getter
@AllArgsConstructor
public final class DisableAccountCommand {

    private final String targetUserId;
    private final String reason;
    private final String operatorId;

    /**
     * 禁用账号命令处理器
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
        public void handle(DisableAccountCommand command) {
            // 1. 加载聚合
            UserAccount aggregate = userAccountRepository.findById(new UserId(command.getTargetUserId()));
            if (aggregate == null) {
                throw new DomainException("USER_NOT_FOUND", "User not found");
            }

            // 2. 调用聚合业务方法
            aggregate.disable(command.getOperatorId(), command.getReason());

            // 3. 保存聚合
            userAccountRepository.save(aggregate);
        }
    }
}
