package cn.tigger.ddd.demo.domain.verification.command;

import org.springframework.stereotype.Component;

import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.model.Channel;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.repository.VerificationCodeRepository;
import cn.tigger.ddd.demo.domain.verification.service.VerificationCodeThrottlePolicy;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.UUID;

/**
 * 发送验证码命令
 */
@Getter
@AllArgsConstructor
public final class SendVerificationCodeCommand {

    private final String target;
    private final CodePurpose purpose;
    private final Channel channel;

    /**
     * 发送验证码命令处理器
     */
    @Component
    @AllArgsConstructor
    public static class Handler {

        private static final SecureRandom RANDOM = new SecureRandom();

        private final VerificationCodeRepository verificationCodeRepository;
        private final VerificationCodeThrottlePolicy verificationCodeThrottlePolicy;

        /**
         * 处理命令
         *
         * @return 验证码ID
         */
        public VerificationCodeId handle(SendVerificationCodeCommand command) {
            // 1. 前置校验
            verificationCodeThrottlePolicy.checkSendable(command.getTarget(), command.getPurpose());

            // 2. 创建聚合
            VerificationCodeId id = new VerificationCodeId(UUID.randomUUID().toString());
            VerificationCode aggregate = VerificationCode.create(
                    id,
                    command.getTarget(),
                    randomCode(),
                    command.getPurpose(),
                    command.getChannel(),
                    300
            );

            // 3. 保存聚合
            verificationCodeRepository.save(aggregate);

            // 4. 返回聚合ID
            return id;
        }

        private String randomCode() {
            int value = RANDOM.nextInt(1_000_000);
            return String.format(Locale.ROOT, "%06d", value);
        }
    }
}
