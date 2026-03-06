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
 * RebindEmailCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class RebindEmailCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private VerificationTokenVerifier verificationTokenVerifier;

    @InjectMocks
    private RebindEmailCommand.Handler handler;

    private UserAccount createActiveAccount() {
        return UserAccount.create(
                new UserId("user-001"),
                new Username("testuser"),
                new Password("encrypted-pwd"),
                Email.of("test@example.com"),
                Phone.of("13800138000")
        );
    }

    @Test
    void handle_换绑邮箱成功_应校验token并保存聚合() {
        UserAccount account = createActiveAccount();
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        RebindEmailCommand command = new RebindEmailCommand("user-001", "new@example.com", "token-123");

        handler.handle(command);

        verify(verificationTokenVerifier).verify("token-123", "new@example.com", "REBIND_EMAIL");
        verify(userAccountRepository).save(account);
    }

    @Test
    void handle_当用户不存在_应抛出USER_NOT_FOUND() {
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(null);

        RebindEmailCommand command = new RebindEmailCommand("nonexistent", "new@x.com", "token");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("USER_NOT_FOUND", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void handle_当验证码无效_应抛出异常() {
        doThrow(new DomainException("INVALID_TOKEN", "Token is invalid"))
                .when(verificationTokenVerifier).verify(anyString(), anyString(), anyString());

        RebindEmailCommand command = new RebindEmailCommand("user-001", "new@x.com", "bad-token");

        assertThrows(DomainException.class, () -> handler.handle(command));
        verify(userAccountRepository, never()).save(any());
    }
}
