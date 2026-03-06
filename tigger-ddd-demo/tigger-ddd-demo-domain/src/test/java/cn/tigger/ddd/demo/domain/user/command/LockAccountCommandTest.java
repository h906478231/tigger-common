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
 * LockAccountCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class LockAccountCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private LockAccountCommand.Handler handler;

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
    void handle_锁定账号成功_应调用聚合lockBySystem并保存() {
        UserAccount account = createActiveAccount();
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        LockAccountCommand command = new LockAccountCommand("user-001");

        handler.handle(command);

        assertEquals(AccountStatus.LOCKED, account.getAccountStatus());
        verify(userAccountRepository).save(account);
    }

    @Test
    void handle_当用户不存在_应抛出USER_NOT_FOUND() {
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(null);

        LockAccountCommand command = new LockAccountCommand("nonexistent");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("USER_NOT_FOUND", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void handle_当账号已禁用_应抛出ACCOUNT_DISABLED() {
        UserAccount account = createActiveAccount();
        account.disable("admin", "reason");
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        LockAccountCommand command = new LockAccountCommand("user-001");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("ACCOUNT_DISABLED", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }
}
