package cn.tigger.ddd.demo.domain.verification.command;

import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationChannel;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class SendVerificationCodeCommand {

    private final VerificationTarget target;
    private final CodePurpose purpose;
    private final VerificationChannel channel;
}