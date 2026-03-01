package cn.tigger.ddd.demo.domain.user.service;

import cn.tigger.ddd.demo.domain.user.command.InvalidateSessionCommand;
import cn.tigger.ddd.demo.domain.user.event.PasswordResetEvent;
import lombok.AllArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 重置密码后会话失效策略
 */
@Component
@AllArgsConstructor
public class PasswordResetSessionInvalidatePolicy {

    private final InvalidateSessionCommand.Handler invalidateSessionCommandHandler;

    /**
     * 监听重置密码事件并触发会话失效命令
     */
    @EventListener
    public void handlePasswordReset(PasswordResetEvent event) {
        InvalidateSessionCommand command = new InvalidateSessionCommand(event.getUserId(), "PASSWORD_RESET");
        invalidateSessionCommandHandler.handle(command);
    }
}
