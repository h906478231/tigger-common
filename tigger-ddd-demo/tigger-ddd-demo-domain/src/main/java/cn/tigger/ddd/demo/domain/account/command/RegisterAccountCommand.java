package cn.tigger.ddd.demo.domain.account.command;

import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.domain.account.model.PlainPassword;
import cn.tigger.ddd.demo.domain.account.model.Username;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTokenValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class RegisterAccountCommand {

    private final Username username;
    private final PlainPassword plainPassword;
    private final Email email;
    private final Phone phone;
    private final VerificationTokenValue verificationToken;
}
