package cn.tigger.ddd.demo.domain.account.command;

import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTokenValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class RebindEmailCommand {

    private final UserId userId;
    private final Email newEmail;
    private final VerificationTokenValue verificationToken;
}
