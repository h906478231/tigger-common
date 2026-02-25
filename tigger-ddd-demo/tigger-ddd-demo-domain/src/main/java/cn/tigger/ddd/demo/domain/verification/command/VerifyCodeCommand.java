package cn.tigger.ddd.demo.domain.verification.command;

import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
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

}
