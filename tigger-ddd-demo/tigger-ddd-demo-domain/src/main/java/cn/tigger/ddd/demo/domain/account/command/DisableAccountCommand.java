package cn.tigger.ddd.demo.domain.account.command;

import cn.tigger.ddd.demo.domain.account.model.UserId;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class DisableAccountCommand {

    private final UserId targetUserId;
    private final String reason;
    private final UserId operatorId;
}
