package cn.tigger.ddd.demo.domain.user.service;

import cn.tigger.ddd.demo.domain.user.command.InvalidateSessionCommand;
import cn.tigger.ddd.demo.domain.user.event.PasswordResetEvent;

/**
 * 重置密码后会话失效策略（预留）
 */
public class PasswordResetSessionInvalidatePolicy {

    /**
     * 根据重置密码事件生成会话失效命令（当前仅预留）
     */
    public InvalidateSessionCommand on(PasswordResetEvent event) {
        return new InvalidateSessionCommand(event.getUserId(), "PASSWORD_RESET");
    }
}
