package cn.tigger.ddd.demo.domain.user.service;

import cn.tigger.ddd.demo.domain.user.command.InvalidateSessionCommand;
import cn.tigger.ddd.demo.domain.user.event.PasswordResetEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;

/**
 * PasswordResetSessionInvalidatePolicy单元测试
 */
@ExtendWith(MockitoExtension.class)
class PasswordResetSessionInvalidatePolicyTest {

    @Mock
    private InvalidateSessionCommand.Handler invalidateSessionCommandHandler;

    @InjectMocks
    private PasswordResetSessionInvalidatePolicy policy;

    @Test
    void handlePasswordReset_应触发InvalidateSessionCommand且reason为PASSWORD_RESET() {
        // Given: 重置密码事件
        PasswordResetEvent event = new PasswordResetEvent("user-001", LocalDateTime.now());

        // When: Policy处理事件
        policy.handlePasswordReset(event);

        // Then: 触发了会话失效命令
        verify(invalidateSessionCommandHandler).handle(argThat(command ->
                "user-001".equals(command.getUserId())
                        && "PASSWORD_RESET".equals(command.getReason())
        ));
    }
}
