package cn.tigger.ddd.demo.domain.user.command;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.*;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.user.service.VerificationTokenVerifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * ResetPasswordCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class ResetPasswordCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private VerificationTokenVerifier verificationTokenVerifier;

    @Mock
    private PasswordEncryptor passwordEncryptor;

    @InjectMocks
    private ResetPasswordCommand.Handler handler;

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
    void handle_重置密码成功_应校验token并保存聚合() {
        UserAccount account = createActiveAccount();
        when(userAccountRepository.findByUsername(any(Username.class))).thenReturn(account);
        when(passwordEncryptor.encrypt("newPwd123")).thenReturn("new-encrypted");

        ResetPasswordCommand command = new ResetPasswordCommand("testuser", "newPwd123", "token-123");

        handler.handle(command);

        verify(verificationTokenVerifier).verify("token-123", "testuser", "RESET_PASSWORD");
        verify(userAccountRepository).save(account);
    }

    @Test
    void handle_当用户不存在_应抛出USER_NOT_FOUND() {
        when(userAccountRepository.findByUsername(any(Username.class))).thenReturn(null);

        ResetPasswordCommand command = new ResetPasswordCommand("nonexistent", "newPwd", "token");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("USER_NOT_FOUND", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void handle_当验证码无效_应抛出异常且不加载聚合() {
        doThrow(new DomainException("INVALID_TOKEN", "Token is invalid"))
                .when(verificationTokenVerifier).verify(anyString(), anyString(), anyString());

        ResetPasswordCommand command = new ResetPasswordCommand("testuser", "newPwd", "bad-token");

        assertThrows(DomainException.class, () -> handler.handle(command));
        verify(userAccountRepository, never()).findByUsername(any());
        verify(userAccountRepository, never()).save(any());
    }
}
