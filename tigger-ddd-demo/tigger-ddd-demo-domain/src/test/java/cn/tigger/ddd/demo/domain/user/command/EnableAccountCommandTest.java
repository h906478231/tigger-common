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
 * EnableAccountCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class EnableAccountCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private EnableAccountCommand.Handler handler;

    private UserAccount createDisabledAccount() {
        UserAccount account = UserAccount.create(
                new UserId("user-001"),
                new Username("testuser"),
                new Password("encrypted-pwd"),
                Email.of("test@example.com"),
                Phone.empty()
        );
        account.disable("admin", "违规");
        return account;
    }

    @Test
    void handle_启用账号成功_应调用聚合方法并保存() {
        UserAccount account = createDisabledAccount();
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        EnableAccountCommand command = new EnableAccountCommand("user-001", "admin-001");

        handler.handle(command);

        assertEquals(AccountStatus.ACTIVE, account.getAccountStatus());
        verify(userAccountRepository).save(account);
    }

    @Test
    void handle_当用户不存在_应抛出USER_NOT_FOUND() {
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(null);

        EnableAccountCommand command = new EnableAccountCommand("nonexistent", "admin");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("USER_NOT_FOUND", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void handle_当账号非DISABLED_应抛出INVALID_STATUS() {
        UserAccount account = UserAccount.create(
                new UserId("user-001"),
                new Username("testuser"),
                new Password("pwd"),
                Email.of("a@b.com"),
                Phone.empty()
        );
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        EnableAccountCommand command = new EnableAccountCommand("user-001", "admin");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("INVALID_STATUS", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }
}
