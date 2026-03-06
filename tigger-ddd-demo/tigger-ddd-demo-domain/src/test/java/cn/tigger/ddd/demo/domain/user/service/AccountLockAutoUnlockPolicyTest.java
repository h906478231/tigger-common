package cn.tigger.ddd.demo.domain.user.service;

import cn.tigger.ddd.demo.domain.user.command.UnlockAccountCommand;
import cn.tigger.ddd.demo.domain.user.event.AccountLockedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;

/**
 * AccountLockAutoUnlockPolicy单元测试
 */
@ExtendWith(MockitoExtension.class)
class AccountLockAutoUnlockPolicyTest {

    @Mock
    private UnlockAccountCommand.Handler unlockAccountCommandHandler;

    @InjectMocks
    private AccountLockAutoUnlockPolicy policy;

    @Test
    void handleAccountLocked_应触发UnlockAccountCommand() {
        // Given: 锁定事件
        LocalDateTime now = LocalDateTime.now();
        AccountLockedEvent event = new AccountLockedEvent(
                "user-001", now, now.plusMinutes(5), 1
        );

        // When: Policy处理事件
        policy.handleAccountLocked(event);

        // Then: 触发了解锁命令，operatorId为null（系统自动解锁）
        verify(unlockAccountCommandHandler).handle(argThat(command ->
                "user-001".equals(command.getUserId()) && command.getOperatorId() == null
        ));
    }
}
