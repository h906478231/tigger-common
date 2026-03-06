package cn.tigger.ddd.demo.domain.user.aggregate;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.event.AccountLockedEvent;
import cn.tigger.ddd.demo.domain.user.event.AccountLoggedInEvent;
import cn.tigger.ddd.demo.domain.user.event.LoginFailedEvent;
import cn.tigger.ddd.demo.domain.user.model.AccountStatus;
import cn.tigger.ddd.demo.domain.user.model.Email;
import cn.tigger.ddd.demo.domain.user.model.Password;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.Phone;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.model.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UserAccount聚合根 —— 登录业务单元测试
 */
class UserAccountLoginTest {

    private PasswordEncryptor encryptor;

    @BeforeEach
    void setUp() {
        // 简单的测试用加密器：encrypt 原样返回，matches 直接比较
        encryptor = new PasswordEncryptor() {
            @Override
            public String encrypt(String raw) {
                return raw;
            }

            @Override
            public boolean matches(String raw, String encrypted) {
                return raw != null && raw.equals(encrypted);
            }
        };
    }

    // ========== 辅助方法 ==========

    private UserAccount createActiveAccount() {
        UserAccount account = UserAccount.create(
                new UserId("user-001"),
                new Username("testuser"),
                new Password("password123"),
                Email.of("test@example.com"),
                Phone.empty()
        );
        account.clearEvents();
        return account;
    }

    // ========== 登录成功路径 ==========

    @Test
    void login_当密码正确_应登录成功并产生AccountLoggedInEvent() {
        // Given: 正常激活状态的账号
        UserAccount account = createActiveAccount();

        // When: 使用正确密码登录
        account.login("password123", encryptor);

        // Then: 产生了登录成功事件
        List<DomainEvent> events = account.getDomainEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof AccountLoggedInEvent);

        AccountLoggedInEvent event = (AccountLoggedInEvent) events.get(0);
        assertEquals("user-001", event.getUserId());
        assertNotNull(event.getLoginAt());
    }

    @Test
    void login_成功后_应重置失败计数和锁定计数() {
        // Given: 已有几次失败登录的账号
        UserAccount account = createActiveAccount();
        for (int i = 0; i < 3; i++) {
            try {
                account.login("wrong-password", encryptor);
            } catch (DomainException ignored) {
            }
        }
        account.clearEvents();

        // When: 使用正确密码登录
        account.login("password123", encryptor);

        // Then: 失败计数归零
        assertEquals(0, account.getFailedLoginCount());
        assertEquals(0, account.getLockCount());
        assertNull(account.getLockedUntil());
        assertEquals(AccountStatus.ACTIVE, account.getAccountStatus());
    }

    // ========== 登录失败 —— 密码错误 ==========

    @Test
    void login_当密码错误_应抛出INVALID_PASSWORD异常() {
        // Given: 正常账号
        UserAccount account = createActiveAccount();

        // When & Then: 密码错误抛出异常
        DomainException exception = assertThrows(
                DomainException.class,
                () -> account.login("wrong-password", encryptor)
        );
        assertEquals("INVALID_PASSWORD", exception.getCode());
    }

    @Test
    void login_当密码错误_应递增失败计数并产生LoginFailedEvent() {
        // Given: 正常账号
        UserAccount account = createActiveAccount();

        // When: 尝试错误密码
        try {
            account.login("wrong-password", encryptor);
        } catch (DomainException ignored) {
        }

        // Then: 失败计数递增
        assertEquals(1, account.getFailedLoginCount());

        // Then: 产生了LoginFailedEvent
        List<DomainEvent> events = account.getDomainEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof LoginFailedEvent);

        LoginFailedEvent event = (LoginFailedEvent) events.get(0);
        assertEquals("user-001", event.getUserId());
        assertEquals(1, event.getCurrentFailedCount());
    }

    // ========== 登录失败 —— 连续失败5次触发锁定 ==========

    @Test
    void login_当连续失败5次_应锁定账号并产生AccountLockedEvent() {
        // Given: 正常账号
        UserAccount account = createActiveAccount();

        // When: 连续5次错误密码
        for (int i = 0; i < 5; i++) {
            try {
                account.login("wrong-password", encryptor);
            } catch (DomainException ignored) {
            }
        }

        // Then: 账号被锁定
        assertEquals(AccountStatus.LOCKED, account.getAccountStatus());
        assertEquals(5, account.getFailedLoginCount());
        assertEquals(1, account.getLockCount());
        assertNotNull(account.getLockedUntil());

        // Then: 最后一个事件应包含AccountLockedEvent
        List<DomainEvent> events = account.getDomainEvents();
        boolean hasLockedEvent = events.stream()
                .anyMatch(e -> e instanceof AccountLockedEvent);
        assertTrue(hasLockedEvent, "应产生AccountLockedEvent");

        AccountLockedEvent lockedEvent = events.stream()
                .filter(e -> e instanceof AccountLockedEvent)
                .map(e -> (AccountLockedEvent) e)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("应产生AccountLockedEvent"));
        assertEquals("user-001", lockedEvent.getUserId());
        assertEquals(1, lockedEvent.getLockCount());
    }

    // ========== 登录失败 —— 账号已禁用 ==========

    @Test
    void login_当账号已禁用_应抛出ACCOUNT_DISABLED异常() {
        // Given: 已禁用的账号
        UserAccount account = createActiveAccount();
        account.disable("admin-001", "违规操作");
        account.clearEvents();

        // When & Then: 登录抛出异常
        DomainException exception = assertThrows(
                DomainException.class,
                () -> account.login("password123", encryptor)
        );
        assertEquals("ACCOUNT_DISABLED", exception.getCode());

        // Then: 不应产生任何事件
        assertTrue(account.getDomainEvents().isEmpty());
    }

    // ========== 登录失败 —— 账号已锁定且未过期 ==========

    @Test
    void login_当账号已锁定且未过期_应抛出ACCOUNT_LOCKED异常() {
        // Given: 连续5次失败导致锁定的账号
        UserAccount account = createActiveAccount();
        for (int i = 0; i < 5; i++) {
            try {
                account.login("wrong-password", encryptor);
            } catch (DomainException ignored) {
            }
        }
        assertEquals(AccountStatus.LOCKED, account.getAccountStatus());
        account.clearEvents();

        // When & Then: 再次登录抛出锁定异常
        DomainException exception = assertThrows(
                DomainException.class,
                () -> account.login("password123", encryptor)
        );
        assertEquals("ACCOUNT_LOCKED", exception.getCode());
    }

    // ========== 不变量测试 ==========

    @Test
    void login_应维护不变量_失败计数不超过触发锁定后的值() {
        // Given: 正常账号
        UserAccount account = createActiveAccount();

        // When: 连续失败4次（未触发锁定）
        for (int i = 0; i < 4; i++) {
            try {
                account.login("wrong-password", encryptor);
            } catch (DomainException ignored) {
            }
        }

        // Then: 失败计数正确，账号仍为ACTIVE
        assertEquals(4, account.getFailedLoginCount());
        assertEquals(AccountStatus.ACTIVE, account.getAccountStatus());
    }

    @Test
    void login_应维护不变量_成功登录后状态始终为ACTIVE() {
        // Given: 有过失败记录但未锁定的账号
        UserAccount account = createActiveAccount();
        for (int i = 0; i < 3; i++) {
            try {
                account.login("wrong-password", encryptor);
            } catch (DomainException ignored) {
            }
        }
        account.clearEvents();

        // When: 成功登录
        account.login("password123", encryptor);

        // Then: 状态为ACTIVE，所有锁定相关字段重置
        assertEquals(AccountStatus.ACTIVE, account.getAccountStatus());
        assertEquals(0, account.getFailedLoginCount());
        assertEquals(0, account.getLockCount());
        assertNull(account.getLockedUntil());
    }
}
