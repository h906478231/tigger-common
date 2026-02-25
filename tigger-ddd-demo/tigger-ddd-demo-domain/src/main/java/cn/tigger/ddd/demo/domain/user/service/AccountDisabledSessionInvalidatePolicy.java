package cn.tigger.ddd.demo.domain.user.service;

import cn.tigger.ddd.demo.domain.user.command.InvalidateSessionCommand;
import cn.tigger.ddd.demo.domain.user.event.AccountDisabledEvent;

/**
 * 禁用后会话失效策略（预留）
 */
public class AccountDisabledSessionInvalidatePolicy {

    /**
     * 根据禁用事件生成会话失效命令（当前仅预留）
     */
    public InvalidateSessionCommand on(AccountDisabledEvent event) {
        return new InvalidateSessionCommand(event.getUserId(), "ACCOUNT_DISABLED");
    }
}
