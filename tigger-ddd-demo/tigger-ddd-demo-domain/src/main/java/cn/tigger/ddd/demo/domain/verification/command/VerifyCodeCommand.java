package cn.tigger.ddd.demo.domain.verification.command;

import org.springframework.stereotype.Component;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import cn.tigger.ddd.demo.domain.verification.repository.VerificationCodeRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 校验验证码命令
 */
@Getter
@AllArgsConstructor
public final class VerifyCodeCommand {

    private final String target;
    private final String code;
    private final CodePurpose purpose;

    /**
     * 校验验证码命令处理器
     */
    @Component
    @AllArgsConstructor
    public static class Handler {

        private final VerificationCodeRepository verificationCodeRepository;

        /**
         * 处理命令
         *
         * @return 验证凭证
         */
        public VerificationToken handle(VerifyCodeCommand command) {
            // 1. 加载聚合
            VerificationCode aggregate = verificationCodeRepository
                    .findLatestByTargetAndPurpose(command.getTarget(), command.getPurpose())
                    .orElseThrow(() -> new DomainException("CODE_NOT_FOUND", "Verification code not found"));

            // 2. 调用聚合业务方法
            VerificationToken token = aggregate.verify(command.getCode());

            // 3. 保存聚合
            verificationCodeRepository.save(aggregate);

            // 4. 返回结果
            return token;
        }
    }
}
