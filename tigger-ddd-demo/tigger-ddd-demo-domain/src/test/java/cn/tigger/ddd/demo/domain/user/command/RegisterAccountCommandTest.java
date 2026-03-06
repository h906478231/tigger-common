package cn.tigger.ddd.demo.domain.user.command;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.model.Username;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.user.service.UsernameUniquenessChecker;
import cn.tigger.ddd.demo.domain.user.service.VerificationTokenVerifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * RegisterAccountCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class RegisterAccountCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private UsernameUniquenessChecker usernameUniquenessChecker;

    @Mock
    private VerificationTokenVerifier verificationTokenVerifier;

    @Mock
    private PasswordEncryptor passwordEncryptor;

    @InjectMocks
    private RegisterAccountCommand.Handler handler;

    @Test
    void handle_注册成功_应保存聚合并返回UserId() {
        // Given: 有效的注册命令
        RegisterAccountCommand command = new RegisterAccountCommand(
                "newuser", "password123", "new@example.com", null, "token-123"
        );
        when(passwordEncryptor.encrypt("password123")).thenReturn("encrypted-pwd");

        // When: 处理命令
        UserId result = handler.handle(command);

        // Then: 返回了UserId
        assertNotNull(result);
        assertNotNull(result.getValue());

        // Then: 保存了聚合
        verify(userAccountRepository).save(any(UserAccount.class));
        verify(usernameUniquenessChecker).checkUnique(any(Username.class));
        verify(verificationTokenVerifier).verify("token-123", "new@example.com", "REGISTER");
    }

    @Test
    void handle_当用户名重复_应抛出异常且不保存() {
        // Given: 用户名已存在
        doThrow(new DomainException("USERNAME_DUPLICATE", "Username already exists"))
                .when(usernameUniquenessChecker).checkUnique(any(Username.class));

        RegisterAccountCommand command = new RegisterAccountCommand(
                "existuser", "password123", "a@b.com", null, "token-123"
        );

        // When & Then
        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("USERNAME_DUPLICATE", ex.getCode());

        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void handle_当验证码无效_应抛出异常且不保存() {
        // Given: 验证码无效
        doThrow(new DomainException("INVALID_TOKEN", "Token is invalid"))
                .when(verificationTokenVerifier).verify(anyString(), anyString(), anyString());

        RegisterAccountCommand command = new RegisterAccountCommand(
                "newuser", "password123", "a@b.com", null, "bad-token"
        );

        // When & Then
        assertThrows(DomainException.class, () -> handler.handle(command));
        verify(userAccountRepository, never()).save(any());
    }
}
