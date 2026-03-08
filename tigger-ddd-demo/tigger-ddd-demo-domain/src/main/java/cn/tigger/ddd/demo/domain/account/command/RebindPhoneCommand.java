package cn.tigger.ddd.demo.domain.account.command;

import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTokenValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class RebindPhoneCommand {

    private final UserId userId;
    private final Phone newPhone;
    private final VerificationTokenValue verificationToken;
}
