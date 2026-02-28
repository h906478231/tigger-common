package cn.tigger.ddd.demo.domain.user.command;

import org.springframework.stereotype.Component;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.Phone;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.user.service.VerificationTokenVerifier;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 换绑手机号命令
 */
@Getter
@AllArgsConstructor
public final class RebindPhoneCommand {

    private final String userId;
    private final String newPhone;
    private final String verificationToken;

    /**
     * 换绑手机号命令处理器
     */
    @Component
    @AllArgsConstructor
    public static class Handler {

        private final UserAccountRepository userAccountRepository;
        private final VerificationTokenVerifier verificationTokenVerifier;

        /**
         * 处理命令
         *
         * @param command 命令
         */
        public void handle(RebindPhoneCommand command) {
            // 1. 前置校验
            verificationTokenVerifier.verify(command.getVerificationToken(), command.getNewPhone(), "REBIND_PHONE");

            // 2. 加载聚合
            UserAccount aggregate = userAccountRepository.findById(new UserId(command.getUserId()));
            if (aggregate == null) {
                throw new DomainException("USER_NOT_FOUND", "User not found");
            }

            // 3. 调用聚合业务方法
            aggregate.rebindPhone(Phone.of(command.getNewPhone()));

            // 4. 保存聚合
            userAccountRepository.save(aggregate);
        }
    }
}
