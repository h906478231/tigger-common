package cn.tigger.ddd.demo.domain.account.command;

import cn.tigger.ddd.demo.domain.account.model.PlainPassword;
import cn.tigger.ddd.demo.domain.account.model.Username;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTokenValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class ResetPasswordCommand {

    private final Username username;
    private final PlainPassword newPlainPassword;
    private final VerificationTokenValue verificationToken;
}
