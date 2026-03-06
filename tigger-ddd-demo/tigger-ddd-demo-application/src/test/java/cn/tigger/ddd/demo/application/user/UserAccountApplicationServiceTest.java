package cn.tigger.ddd.demo.application.user;

import cn.tigger.ddd.demo.application.common.dto.CommandResultDTO;
import cn.tigger.ddd.demo.application.common.dto.UserIdDTO;
import cn.tigger.ddd.demo.application.user.req.ChangePasswordReq;
import cn.tigger.ddd.demo.application.user.req.DisableAccountReq;
import cn.tigger.ddd.demo.application.user.req.EnableAccountReq;
import cn.tigger.ddd.demo.application.user.req.LockAccountReq;
import cn.tigger.ddd.demo.application.user.req.LoginReq;
import cn.tigger.ddd.demo.application.user.req.LogoutReq;
import cn.tigger.ddd.demo.application.user.req.RebindEmailReq;
import cn.tigger.ddd.demo.application.user.req.RebindPhoneReq;
import cn.tigger.ddd.demo.application.user.req.RegisterAccountReq;
import cn.tigger.ddd.demo.application.user.req.ResetPasswordReq;
import cn.tigger.ddd.demo.application.user.req.UnlockAccountReq;
import cn.tigger.ddd.demo.application.user.req.UpdateProfileReq;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.command.ChangePasswordCommand;
import cn.tigger.ddd.demo.domain.user.command.DisableAccountCommand;
import cn.tigger.ddd.demo.domain.user.command.EnableAccountCommand;
import cn.tigger.ddd.demo.domain.user.command.LockAccountCommand;
import cn.tigger.ddd.demo.domain.user.command.LoginCommand;
import cn.tigger.ddd.demo.domain.user.command.LogoutCommand;
import cn.tigger.ddd.demo.domain.user.command.RebindEmailCommand;
import cn.tigger.ddd.demo.domain.user.command.RebindPhoneCommand;
import cn.tigger.ddd.demo.domain.user.command.RegisterAccountCommand;
import cn.tigger.ddd.demo.domain.user.command.ResetPasswordCommand;
import cn.tigger.ddd.demo.domain.user.command.UnlockAccountCommand;
import cn.tigger.ddd.demo.domain.user.command.UpdateProfileCommand;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * UserAccountApplicationService应用层单元测试
 */
@ExtendWith(MockitoExtension.class)
class UserAccountApplicationServiceTest {

    @Mock
    private RegisterAccountCommand.Handler registerAccountCommandHandler;
    @Mock
    private LoginCommand.Handler loginCommandHandler;
    @Mock
    private LogoutCommand.Handler logoutCommandHandler;
    @Mock
    private UpdateProfileCommand.Handler updateProfileCommandHandler;
    @Mock
    private ChangePasswordCommand.Handler changePasswordCommandHandler;
    @Mock
    private ResetPasswordCommand.Handler resetPasswordCommandHandler;
    @Mock
    private RebindPhoneCommand.Handler rebindPhoneCommandHandler;
    @Mock
    private RebindEmailCommand.Handler rebindEmailCommandHandler;
    @Mock
    private DisableAccountCommand.Handler disableAccountCommandHandler;
    @Mock
    private EnableAccountCommand.Handler enableAccountCommandHandler;
    @Mock
    private LockAccountCommand.Handler lockAccountCommandHandler;
    @Mock
    private UnlockAccountCommand.Handler unlockAccountCommandHandler;

    @InjectMocks
    private UserAccountApplicationService service;

    private void assertSuccess(CommandResultDTO result) {
        assertTrue(result.isSuccess());
        assertEquals("OK", result.getMessage());
    }

    private void assertOnlyInteractedWith(Object expectedMock) {
        Object[] allMocks = {
                registerAccountCommandHandler,
                loginCommandHandler,
                logoutCommandHandler,
                updateProfileCommandHandler,
                changePasswordCommandHandler,
                resetPasswordCommandHandler,
                rebindPhoneCommandHandler,
                rebindEmailCommandHandler,
                disableAccountCommandHandler,
                enableAccountCommandHandler,
                lockAccountCommandHandler,
                unlockAccountCommandHandler
        };

        for (Object mock : allMocks) {
            if (mock != expectedMock) {
                verifyNoInteractions(mock);
            }
        }
        verifyNoMoreInteractions(expectedMock);
    }

    @Test
    void register_成功后_应构建命令并返回UserIdDTO() {
        // Given
        RegisterAccountReq req = new RegisterAccountReq(
                "newuser",
                "password123",
                "new@example.com",
                "13800138000",
                "token-001"
        );
        when(registerAccountCommandHandler.handle(any(RegisterAccountCommand.class)))
                .thenReturn(new UserId("user-001"));

        // When
        UserIdDTO result = service.register(req);

        // Then
        assertEquals("user-001", result.getUserId());

        ArgumentCaptor<RegisterAccountCommand> captor = ArgumentCaptor.forClass(RegisterAccountCommand.class);
        verify(registerAccountCommandHandler).handle(captor.capture());
        RegisterAccountCommand command = captor.getValue();
        assertEquals("newuser", command.getUsername());
        assertEquals("password123", command.getPassword());
        assertEquals("new@example.com", command.getEmail());
        assertEquals("13800138000", command.getPhone());
        assertEquals("token-001", command.getVerificationToken());
        assertOnlyInteractedWith(registerAccountCommandHandler);
    }

    @Test
    void register_当处理器抛出异常_应向上抛出() {
        // Given
        RegisterAccountReq req = new RegisterAccountReq(
                "newuser",
                "password123",
                "new@example.com",
                "13800138000",
                "token-001"
        );
        when(registerAccountCommandHandler.handle(any(RegisterAccountCommand.class)))
                .thenThrow(new DomainException("USERNAME_DUPLICATE", "用户名重复"));

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> service.register(req));
        assertEquals("USERNAME_DUPLICATE", exception.getCode());
        verify(registerAccountCommandHandler).handle(any(RegisterAccountCommand.class));
        assertOnlyInteractedWith(registerAccountCommandHandler);
    }

    @Test
    void login_成功后_应构建命令并返回成功结果() {
        // Given
        LoginReq req = new LoginReq("testuser", "password123");

        // When
        CommandResultDTO result = service.login(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<LoginCommand> captor = ArgumentCaptor.forClass(LoginCommand.class);
        verify(loginCommandHandler).handle(captor.capture());
        LoginCommand command = captor.getValue();
        assertEquals("testuser", command.getUsername());
        assertEquals("password123", command.getPassword());
        assertOnlyInteractedWith(loginCommandHandler);
    }

    @Test
    void login_当处理器抛出异常_应向上抛出() {
        // Given
        LoginReq req = new LoginReq("testuser", "bad-password");
        doThrow(new DomainException("INVALID_PASSWORD", "密码错误"))
                .when(loginCommandHandler)
                .handle(any(LoginCommand.class));

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> service.login(req));
        assertEquals("INVALID_PASSWORD", exception.getCode());
        verify(loginCommandHandler).handle(any(LoginCommand.class));
        assertOnlyInteractedWith(loginCommandHandler);
    }

    @Test
    void logout_成功后_应构建命令并返回成功结果() {
        // Given
        LogoutReq req = new LogoutReq("user-001");

        // When
        CommandResultDTO result = service.logout(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<LogoutCommand> captor = ArgumentCaptor.forClass(LogoutCommand.class);
        verify(logoutCommandHandler).handle(captor.capture());
        assertEquals("user-001", captor.getValue().getUserId());
        assertOnlyInteractedWith(logoutCommandHandler);
    }

    @Test
    void updateProfile_成功后_应构建命令并返回成功结果() {
        // Given
        UpdateProfileReq req = new UpdateProfileReq("user-001", "新昵称", "avatar.png");

        // When
        CommandResultDTO result = service.updateProfile(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<UpdateProfileCommand> captor = ArgumentCaptor.forClass(UpdateProfileCommand.class);
        verify(updateProfileCommandHandler).handle(captor.capture());
        UpdateProfileCommand command = captor.getValue();
        assertEquals("user-001", command.getUserId());
        assertEquals("新昵称", command.getNickname());
        assertEquals("avatar.png", command.getAvatar());
        assertOnlyInteractedWith(updateProfileCommandHandler);
    }

    @Test
    void changePassword_成功后_应构建命令并返回成功结果() {
        // Given
        ChangePasswordReq req = new ChangePasswordReq("user-001", "oldPwd", "newPwd");

        // When
        CommandResultDTO result = service.changePassword(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<ChangePasswordCommand> captor = ArgumentCaptor.forClass(ChangePasswordCommand.class);
        verify(changePasswordCommandHandler).handle(captor.capture());
        ChangePasswordCommand command = captor.getValue();
        assertEquals("user-001", command.getUserId());
        assertEquals("oldPwd", command.getOldPassword());
        assertEquals("newPwd", command.getNewPassword());
        assertOnlyInteractedWith(changePasswordCommandHandler);
    }

    @Test
    void resetPassword_成功后_应构建命令并返回成功结果() {
        // Given
        ResetPasswordReq req = new ResetPasswordReq("testuser", "newPwd", "token-001");

        // When
        CommandResultDTO result = service.resetPassword(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<ResetPasswordCommand> captor = ArgumentCaptor.forClass(ResetPasswordCommand.class);
        verify(resetPasswordCommandHandler).handle(captor.capture());
        ResetPasswordCommand command = captor.getValue();
        assertEquals("testuser", command.getUsername());
        assertEquals("newPwd", command.getNewPassword());
        assertEquals("token-001", command.getVerificationToken());
        assertOnlyInteractedWith(resetPasswordCommandHandler);
    }

    @Test
    void rebindPhone_成功后_应构建命令并返回成功结果() {
        // Given
        RebindPhoneReq req = new RebindPhoneReq("user-001", "13900139000", "token-002");

        // When
        CommandResultDTO result = service.rebindPhone(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<RebindPhoneCommand> captor = ArgumentCaptor.forClass(RebindPhoneCommand.class);
        verify(rebindPhoneCommandHandler).handle(captor.capture());
        RebindPhoneCommand command = captor.getValue();
        assertEquals("user-001", command.getUserId());
        assertEquals("13900139000", command.getNewPhone());
        assertEquals("token-002", command.getVerificationToken());
        assertOnlyInteractedWith(rebindPhoneCommandHandler);
    }

    @Test
    void rebindEmail_成功后_应构建命令并返回成功结果() {
        // Given
        RebindEmailReq req = new RebindEmailReq("user-001", "new@example.com", "token-003");

        // When
        CommandResultDTO result = service.rebindEmail(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<RebindEmailCommand> captor = ArgumentCaptor.forClass(RebindEmailCommand.class);
        verify(rebindEmailCommandHandler).handle(captor.capture());
        RebindEmailCommand command = captor.getValue();
        assertEquals("user-001", command.getUserId());
        assertEquals("new@example.com", command.getNewEmail());
        assertEquals("token-003", command.getVerificationToken());
        assertOnlyInteractedWith(rebindEmailCommandHandler);
    }

    @Test
    void disable_成功后_应构建命令并返回成功结果() {
        // Given
        DisableAccountReq req = new DisableAccountReq("user-002", "违规操作", "admin-001");

        // When
        CommandResultDTO result = service.disable(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<DisableAccountCommand> captor = ArgumentCaptor.forClass(DisableAccountCommand.class);
        verify(disableAccountCommandHandler).handle(captor.capture());
        DisableAccountCommand command = captor.getValue();
        assertEquals("user-002", command.getTargetUserId());
        assertEquals("违规操作", command.getReason());
        assertEquals("admin-001", command.getOperatorId());
        assertOnlyInteractedWith(disableAccountCommandHandler);
    }

    @Test
    void enable_成功后_应构建命令并返回成功结果() {
        // Given
        EnableAccountReq req = new EnableAccountReq("user-002", "admin-001");

        // When
        CommandResultDTO result = service.enable(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<EnableAccountCommand> captor = ArgumentCaptor.forClass(EnableAccountCommand.class);
        verify(enableAccountCommandHandler).handle(captor.capture());
        EnableAccountCommand command = captor.getValue();
        assertEquals("user-002", command.getTargetUserId());
        assertEquals("admin-001", command.getOperatorId());
        assertOnlyInteractedWith(enableAccountCommandHandler);
    }

    @Test
    void lock_成功后_应构建命令并返回成功结果() {
        // Given
        LockAccountReq req = new LockAccountReq("user-003");

        // When
        CommandResultDTO result = service.lock(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<LockAccountCommand> captor = ArgumentCaptor.forClass(LockAccountCommand.class);
        verify(lockAccountCommandHandler).handle(captor.capture());
        assertEquals("user-003", captor.getValue().getUserId());
        assertOnlyInteractedWith(lockAccountCommandHandler);
    }

    @Test
    void unlock_成功后_应构建命令并返回成功结果() {
        // Given
        UnlockAccountReq req = new UnlockAccountReq("user-003", "admin-002");

        // When
        CommandResultDTO result = service.unlock(req);

        // Then
        assertSuccess(result);
        ArgumentCaptor<UnlockAccountCommand> captor = ArgumentCaptor.forClass(UnlockAccountCommand.class);
        verify(unlockAccountCommandHandler).handle(captor.capture());
        UnlockAccountCommand command = captor.getValue();
        assertEquals("user-003", command.getUserId());
        assertEquals("admin-002", command.getOperatorId());
        assertOnlyInteractedWith(unlockAccountCommandHandler);
    }
}
