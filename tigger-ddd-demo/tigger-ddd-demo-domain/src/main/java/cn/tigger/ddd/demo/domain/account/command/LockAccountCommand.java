package cn.tigger.ddd.demo.domain.account.command;

import cn.tigger.ddd.demo.domain.account.model.UserId;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class LockAccountCommand {

    private final UserId userId;
}
