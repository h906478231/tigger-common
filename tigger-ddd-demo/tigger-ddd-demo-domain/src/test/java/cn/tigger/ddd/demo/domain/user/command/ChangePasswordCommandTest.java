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
 * ChangePasswordCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class ChangePasswordCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordEncryptor passwordEncryptor;

    @InjectMocks
    private ChangePasswordCommand.Handler handler;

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
    void handle_修改密码成功_应调用聚合方法并保存() {
        UserAccount account = createActiveAccount();
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);
        when(passwordEncryptor.matches("encrypted-pwd", "encrypted-pwd")).thenReturn(true);
        when(passwordEncryptor.encrypt("newPassword456")).thenReturn("new-encrypted");

        ChangePasswordCommand command = new ChangePasswordCommand("user-001", "encrypted-pwd", "newPassword456");

        handler.handle(command);

        verify(userAccountRepository).save(account);
    }

    @Test
    void handle_当用户不存在_应抛出USER_NOT_FOUND() {
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(null);

        ChangePasswordCommand command = new ChangePasswordCommand("nonexistent", "old", "new");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("USER_NOT_FOUND", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void handle_当旧密码错误_应抛出INVALID_PASSWORD() {
        UserAccount account = createActiveAccount();
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);
        when(passwordEncryptor.matches("wrong-old", "encrypted-pwd")).thenReturn(false);

        ChangePasswordCommand command = new ChangePasswordCommand("user-001", "wrong-old", "newPwd");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("INVALID_PASSWORD", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }
}
