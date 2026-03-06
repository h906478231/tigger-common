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
 * UpdateProfileCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class UpdateProfileCommandTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private UpdateProfileCommand.Handler handler;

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
    void handle_修改个人信息成功_应调用聚合方法并保存() {
        UserAccount account = createActiveAccount();
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        UpdateProfileCommand command = new UpdateProfileCommand("user-001", "新昵称", "avatar.png");

        handler.handle(command);

        assertEquals("新昵称", account.getNickname());
        verify(userAccountRepository).save(account);
    }

    @Test
    void handle_当用户不存在_应抛出USER_NOT_FOUND() {
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(null);

        UpdateProfileCommand command = new UpdateProfileCommand("nonexistent", "nick", "avatar");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("USER_NOT_FOUND", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void handle_当账号已禁用_应抛出ACCOUNT_DISABLED() {
        UserAccount account = createActiveAccount();
        account.disable("admin", "违规");
        when(userAccountRepository.findById(any(UserId.class))).thenReturn(account);

        UpdateProfileCommand command = new UpdateProfileCommand("user-001", "nick", "avatar");

        DomainException ex = assertThrows(DomainException.class,
                () -> handler.handle(command));
        assertEquals("ACCOUNT_DISABLED", ex.getCode());
        verify(userAccountRepository, never()).save(any());
    }
}
