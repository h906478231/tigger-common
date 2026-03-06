package cn.tigger.ddd.demo.domain.user.service;

import cn.tigger.ddd.demo.domain.user.command.InvalidateSessionCommand;
import cn.tigger.ddd.demo.domain.user.event.AccountDisabledEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;

/**
 * AccountDisabledSessionInvalidatePolicy单元测试
 */
@ExtendWith(MockitoExtension.class)
class AccountDisabledSessionInvalidatePolicyTest {

    @Mock
    private InvalidateSessionCommand.Handler invalidateSessionCommandHandler;

    @InjectMocks
    private AccountDisabledSessionInvalidatePolicy policy;

    @Test
    void handleAccountDisabled_当有reason_应使用reason作为命令reason() {
        // Given: 带reason的禁用事件
        AccountDisabledEvent event = new AccountDisabledEvent(
                "user-001", "admin-001", "违规操作", "ACTIVE", LocalDateTime.now()
        );

        // When: Policy处理事件
        policy.handleAccountDisabled(event);

        // Then: 触发了会话失效命令，reason为事件的reason
        verify(invalidateSessionCommandHandler).handle(argThat(command ->
                "user-001".equals(command.getUserId())
                        && "违规操作".equals(command.getReason())
        ));
    }

    @Test
    void handleAccountDisabled_当reason为null_应使用ACCOUNT_DISABLED作为命令reason() {
        // Given: reason为null的禁用事件
        AccountDisabledEvent event = new AccountDisabledEvent(
                "user-001", "admin-001", null, "ACTIVE", LocalDateTime.now()
        );

        // When: Policy处理事件
        policy.handleAccountDisabled(event);

        // Then: 触发了会话失效命令，reason为默认值
        verify(invalidateSessionCommandHandler).handle(argThat(command ->
                "user-001".equals(command.getUserId())
                        && "ACCOUNT_DISABLED".equals(command.getReason())
        ));
    }
}
