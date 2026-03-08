package cn.tigger.ddd.demo.domain.account.command;

import cn.tigger.ddd.demo.domain.account.model.PlainPassword;
import cn.tigger.ddd.demo.domain.account.model.Username;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class LoginCommand {

    private final Username username;
    private final PlainPassword plainPassword;
}
