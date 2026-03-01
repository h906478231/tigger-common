package cn.tigger.ddd.demo.domain.user.service;

import cn.tigger.ddd.demo.domain.user.command.InvalidateSessionCommand;
import cn.tigger.ddd.demo.domain.user.event.AccountDisabledEvent;
import lombok.AllArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 禁用后会话失效策略
 */
@Component
@AllArgsConstructor
public class AccountDisabledSessionInvalidatePolicy {

    private final InvalidateSessionCommand.Handler invalidateSessionCommandHandler;

    /**
     * 监听禁用事件并触发会话失效命令
     */
    @EventListener
    public void handleAccountDisabled(AccountDisabledEvent event) {
        InvalidateSessionCommand command = new InvalidateSessionCommand(
                event.getUserId(),
                event.getReason() == null ? "ACCOUNT_DISABLED" : event.getReason()
        );
        invalidateSessionCommandHandler.handle(command);
    }
}
