package cn.tigger.ddd.demo.domain.verification.command;

import cn.tigger.ddd.demo.domain.verification.model.Channel;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 发送验证码命令
 */
@Getter
@AllArgsConstructor
public final class SendVerificationCodeCommand {

    private final String target;
    private final CodePurpose purpose;
    private final Channel channel;

}
