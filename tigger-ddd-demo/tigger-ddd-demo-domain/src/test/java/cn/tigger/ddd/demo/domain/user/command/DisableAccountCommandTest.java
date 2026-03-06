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
 * DisableAccountCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class DisableAccountCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private DisableAccountCommand.Handler handler;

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
    void handle_禁用账号成功_应调用聚合方法并保存() {
        UserAccount account = createActiveAccount();
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        DisableAccountCommand command = new DisableAccountCommand("user-001", "违规操作", "admin-001");

        handler.handle(command);

        assertEquals(AccountStatus.DISABLED, account.getAccountStatus());
        verify(userAccountRepository).save(account);
    }

    @Test
    void handle_当用户不存在_应抛出USER_NOT_FOUND() {
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(null);

        DisableAccountCommand command = new DisableAccountCommand("nonexistent", "reason", "admin");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("USER_NOT_FOUND", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void handle_当账号已禁用_应抛出INVALID_STATUS() {
        UserAccount account = createActiveAccount();
        account.disable("admin", "first disable");
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        DisableAccountCommand command = new DisableAccountCommand("user-001", "again", "admin");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("INVALID_STATUS", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }
}
