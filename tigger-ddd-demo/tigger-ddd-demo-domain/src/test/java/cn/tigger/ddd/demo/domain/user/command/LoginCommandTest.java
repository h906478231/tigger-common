package cn.tigger.ddd.demo.domain.user.command;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.Email;
import cn.tigger.ddd.demo.domain.user.model.Password;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.Phone;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.model.Username;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * LoginCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class LoginCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordEncryptor passwordEncryptor;

    @InjectMocks
    private LoginCommand.Handler handler;

    // ========== 辅助方法 ==========

    private UserAccount createActiveAccount() {
        // 使用简单的PasswordEncryptor创建聚合
        PasswordEncryptor simpleEncryptor = new PasswordEncryptor() {
            @Override
            public String encrypt(String raw) {
                return raw;
            }

            @Override
            public boolean matches(String raw, String encrypted) {
                return raw != null && raw.equals(encrypted);
            }
        };
        return UserAccount.create(
                new UserId("user-001"),
                new Username("testuser"),
                new Password("encrypted-pwd"),
                Email.of("test@example.com"),
                Phone.empty()
        );
    }

    // ========== 成功路径 ==========

    @Test
    void handle_登录成功_应调用聚合login方法并保存() {
        // Given: 已存在的用户
        UserAccount existingAccount = createActiveAccount();
        when(userAccountRepository.findByUsername(any(Username.class)))
                .thenReturn(existingAccount);
        when(passwordEncryptor.matches("password123", "encrypted-pwd"))
                .thenReturn(true);

        // Given: 有效的登录命令
        LoginCommand command = new LoginCommand("testuser", "password123");

        // When: 处理命令
        handler.handle(command);

        // Then: 聚合产生了登录事件
        assertFalse(existingAccount.getDomainEvents().isEmpty());

        // Then: 保存了聚合
        verify(userAccountRepository).save(existingAccount);
    }

    // ========== 异常路径 —— 用户不存在 ==========

    @Test
    void handle_当用户不存在_应抛出USER_NOT_FOUND异常() {
        // Given: 用户不存在
        when(userAccountRepository.findByUsername(any(Username.class)))
                .thenReturn(null);

        // Given: 登录命令
        LoginCommand command = new LoginCommand("nonexistent", "password123");

        // When & Then: 抛出异常
        DomainException exception = assertThrows(
                DomainException.class,
                () -> handler.handle(command)
        );
        assertEquals("USER_NOT_FOUND", exception.getCode());

        // Then: 未保存聚合
        verify(userAccountRepository, never()).save(any());
    }

    // ========== 异常路径 —— 密码错误 ==========

    @Test
    void handle_当密码错误_应抛出INVALID_PASSWORD异常且不保存() {
        // Given: 已存在的用户
        UserAccount existingAccount = createActiveAccount();
        when(userAccountRepository.findByUsername(any(Username.class)))
                .thenReturn(existingAccount);
        when(passwordEncryptor.matches("wrong-password", "encrypted-pwd"))
                .thenReturn(false);

        // Given: 密码错误的命令
        LoginCommand command = new LoginCommand("testuser", "wrong-password");

        // When & Then: 抛出异常
        DomainException exception = assertThrows(
                DomainException.class,
                () -> handler.handle(command)
        );
        assertEquals("INVALID_PASSWORD", exception.getCode());

        // Then: 未保存聚合（异常在save之前抛出）
        verify(userAccountRepository, never()).save(any());
    }

    // ========== 异常路径 —— 账号已禁用 ==========

    @Test
    void handle_当账号已禁用_应抛出ACCOUNT_DISABLED异常() {
        // Given: 已禁用的用户
        UserAccount disabledAccount = createActiveAccount();
        disabledAccount.disable("admin-001", "违规操作");
        when(userAccountRepository.findByUsername(any(Username.class)))
                .thenReturn(disabledAccount);

        // Given: 登录命令
        LoginCommand command = new LoginCommand("testuser", "password123");

        // When & Then: 抛出异常
        DomainException exception = assertThrows(
                DomainException.class,
                () -> handler.handle(command)
        );
        assertEquals("ACCOUNT_DISABLED", exception.getCode());

        // Then: 未保存聚合
        verify(userAccountRepository, never()).save(any());
    }
}
