package cn.tigger.ddd.demo.domain.account.command;

import cn.tigger.ddd.demo.domain.account.model.PlainPassword;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class ChangePasswordCommand {

    private final UserId userId;
    private final PlainPassword oldPlainPassword;
    private final PlainPassword newPlainPassword;
}
