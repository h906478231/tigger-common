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
 * RebindPhoneCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class RebindPhoneCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private VerificationTokenVerifier verificationTokenVerifier;

    @InjectMocks
    private RebindPhoneCommand.Handler handler;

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
    void handle_换绑手机成功_应校验token并保存聚合() {
        UserAccount account = createActiveAccount();
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        RebindPhoneCommand command = new RebindPhoneCommand("user-001", "13900139000", "token-123");

        handler.handle(command);

        verify(verificationTokenVerifier).verify("token-123", "13900139000", "REBIND_PHONE");
        verify(userAccountRepository).save(account);
    }

    @Test
    void handle_当用户不存在_应抛出USER_NOT_FOUND() {
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(null);

        RebindPhoneCommand command = new RebindPhoneCommand("nonexistent", "13900139000", "token");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("USER_NOT_FOUND", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void handle_当验证码无效_应抛出异常() {
        doThrow(new DomainException("INVALID_TOKEN", "Token is invalid"))
                .when(verificationTokenVerifier).verify(anyString(), anyString(), anyString());

        RebindPhoneCommand command = new RebindPhoneCommand("user-001", "13900139000", "bad-token");

        assertThrows(DomainException.class, () -> handler.handle(command));
        verify(userAccountRepository, never()).save(any());
    }
}
