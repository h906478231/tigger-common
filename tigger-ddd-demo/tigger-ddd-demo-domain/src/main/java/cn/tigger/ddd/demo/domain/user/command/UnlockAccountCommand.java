package cn.tigger.ddd.demo.domain.user.command;

import org.springframework.stereotype.Component;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 解锁账号命令
 * <p>operatorId 为 null 表示系统自动解锁，非 null 表示管理员手动解锁</p>
 */
@Getter
@AllArgsConstructor
public final class UnlockAccountCommand {

    private final String userId;
    private final String operatorId;

    /**
     * 解锁账号命令处理器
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
        public void handle(UnlockAccountCommand command) {
            // 1. 加载聚合
            UserAccount aggregate = userAccountRepository.findById(new UserId(command.getUserId()));
            if (aggregate == null) {
                throw new DomainException("USER_NOT_FOUND", "User not found");
            }

            // 2. 调用聚合业务方法
            aggregate.unlock(command.getOperatorId());

            // 3. 保存聚合
            userAccountRepository.save(aggregate);
        }
    }
}
