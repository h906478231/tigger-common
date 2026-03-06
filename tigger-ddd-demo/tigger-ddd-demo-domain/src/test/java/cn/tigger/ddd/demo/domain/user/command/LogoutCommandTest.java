package cn.tigger.ddd.demo.domain.user.command;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.*;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * LogoutCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class LogoutCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private LogoutCommand.Handler handler;

    private UserAccount createActiveAccount() {
        return UserAccount.create(
                new UserId("user-001"),
                new Username("testuser"),
                new Password("encrypted-pwd"),
                Email.of("test@example.com"),
                Phone.empty()
        );
    }

    @Test
    void handle_登出成功_应调用聚合logout方法并保存() {
        // Given
        UserAccount account = createActiveAccount();
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        LogoutCommand command = new LogoutCommand("user-001");

        // When
        handler.handle(command);

        // Then: 聚合产生了登出事件
        assertFalse(account.getDomainEvents().isEmpty());
        verify(userAccountRepository).save(account);
    }

    @Test
    void handle_当用户不存在_应抛出USER_NOT_FOUND() {
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(null);

        LogoutCommand command = new LogoutCommand("nonexistent");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("USER_NOT_FOUND", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }
}
