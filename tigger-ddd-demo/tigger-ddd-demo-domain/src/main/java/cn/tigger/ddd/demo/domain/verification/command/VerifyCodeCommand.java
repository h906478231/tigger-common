package cn.tigger.ddd.demo.domain.verification.command;

import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeValue;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class VerifyCodeCommand {

    private final VerificationTarget target;
    private final VerificationCodeValue code;
    private final CodePurpose purpose;
}
