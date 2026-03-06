package cn.tigger.ddd.demo.domain.user.aggregate;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.event.*;
import cn.tigger.ddd.demo.domain.user.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UserAccount聚合根单元测试（全量业务方法）
 */
class UserAccountTest {

    private PasswordEncryptor encryptor;

    @BeforeEach
    void setUp() {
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
                Phone.of("13800138000")
        );
        account.clearEvents();
        return account;
    }

    private UserAccount createDisabledAccount() {
        UserAccount account = createActiveAccount();
        account.disable("admin-001", "违规操作");
        account.clearEvents();
        return account;
    }

    private UserAccount createLockedAccount() {
        UserAccount account = createActiveAccount();
        account.lockBySystem();
        account.clearEvents();
        return account;
    }

    @SuppressWarnings("unchecked")
    private <T extends DomainEvent> T findEvent(List<DomainEvent> events, Class<T> type) {
        return events.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst()
                .orElse(null);
    }

    // ========== 创建型测试 ==========

    @Test
    void create_成功后_应产生AccountRegisteredEvent() {
        // Given: 有效的创建参数
        UserId id = new UserId("user-001");
        Username username = new Username("testuser");
        Password password = new Password("password123");
        Email email = Email.of("test@example.com");
        Phone phone = Phone.of("13800138000");

        // When: 创建聚合
        UserAccount account = UserAccount.create(id, username, password, email, phone);

        // Then: 聚合状态正确
        assertNotNull(account.getId());
        assertEquals("testuser", account.getUsername().getValue());
        assertEquals(AccountStatus.ACTIVE, account.getAccountStatus());
        assertEquals(0, account.getFailedLoginCount());
        assertEquals(0, account.getLockCount());
        assertNotNull(account.getCreatedAt());

        // Then: 产生了注册事件
        assertEquals(1, account.getDomainEvents().size());
        assertTrue(account.getDomainEvents().get(0) instanceof AccountRegisteredEvent);
        AccountRegisteredEvent event = (AccountRegisteredEvent) account.getDomainEvents().get(0);
        assertEquals("user-001", event.getUserId());
        assertEquals("testuser", event.getUsername());
    }

    @Test
    void create_当id为null_应抛出IllegalArgumentException() {
        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> UserAccount.create(null, new Username("testuser"), new Password("pwd"), Email.of("a@b.com"), Phone.empty()));
    }

    @Test
    void create_当username为null_应抛出IllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> UserAccount.create(new UserId("u1"), null, new Password("pwd"), Email.of("a@b.com"), Phone.empty()));
    }

    @Test
    void create_当password为null_应抛出IllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> UserAccount.create(new UserId("u1"), new Username("testuser"), null, Email.of("a@b.com"), Phone.empty()));
    }

    @Test
    void create_当email和phone都为空_应抛出DomainException() {
        DomainException ex = assertThrows(DomainException.class,
                () -> UserAccount.create(new UserId("u1"), new Username("testuser"), new Password("pwd"), Email.empty(), Phone.empty()));
        assertEquals("CONTACT_REQUIRED", ex.getCode());
    }

    @Test
    void create_当仅提供email_应创建成功() {
        UserAccount account = UserAccount.create(
                new UserId("u1"), new Username("testuser"), new Password("pwd"),
                Email.of("a@b.com"), null
        );
        assertNotNull(account);
        assertEquals(AccountStatus.ACTIVE, account.getAccountStatus());
    }

    @Test
    void create_当仅提供phone_应创建成功() {
        UserAccount account = UserAccount.create(
                new UserId("u1"), new Username("testuser"), new Password("pwd"),
                null, Phone.of("13800138000")
        );
        assertNotNull(account);
    }

    // ========== logout ==========

    @Test
    void logout_成功后_应产生AccountLoggedOutEvent() {
        UserAccount account = createActiveAccount();

        account.logout();

        assertEquals(1, account.getDomainEvents().size());
        assertTrue(account.getDomainEvents().get(0) instanceof AccountLoggedOutEvent);
        AccountLoggedOutEvent event = (AccountLoggedOutEvent) account.getDomainEvents().get(0);
        assertEquals("user-001", event.getUserId());
        assertNotNull(event.getLoggedOutAt());
    }

    // ========== updateProfile ==========

    @Test
    void updateProfile_成功后_应产生ProfileUpdatedEvent() {
        UserAccount account = createActiveAccount();

        account.updateProfile("新昵称", "new-avatar.png");

        assertEquals("新昵称", account.getNickname());
        assertEquals("new-avatar.png", account.getAvatar());
        assertEquals(1, account.getDomainEvents().size());
        ProfileUpdatedEvent event = (ProfileUpdatedEvent) account.getDomainEvents().get(0);
        assertEquals("新昵称", event.getNickname());
        assertEquals("new-avatar.png", event.getAvatar());
    }

    @Test
    void updateProfile_当账号已禁用_应抛出ACCOUNT_DISABLED() {
        UserAccount account = createDisabledAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.updateProfile("nick", "avatar"));
        assertEquals("ACCOUNT_DISABLED", ex.getCode());
    }

    @Test
    void updateProfile_当账号已锁定_应抛出ACCOUNT_LOCKED() {
        UserAccount account = createLockedAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.updateProfile("nick", "avatar"));
        assertEquals("ACCOUNT_LOCKED", ex.getCode());
    }

    // ========== changePassword ==========

    @Test
    void changePassword_成功后_应产生PasswordChangedEvent() {
        UserAccount account = createActiveAccount();

        account.changePassword("password123", "newPassword456", encryptor);

        assertEquals(1, account.getDomainEvents().size());
        assertTrue(account.getDomainEvents().get(0) instanceof PasswordChangedEvent);
    }

    @Test
    void changePassword_当旧密码错误_应抛出INVALID_PASSWORD() {
        UserAccount account = createActiveAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.changePassword("wrong", "newPwd", encryptor));
        assertEquals("INVALID_PASSWORD", ex.getCode());
    }

    @Test
    void changePassword_当新密码为空_应抛出INVALID_NEW_PASSWORD() {
        UserAccount account = createActiveAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.changePassword("password123", "  ", encryptor));
        assertEquals("INVALID_NEW_PASSWORD", ex.getCode());
    }

    @Test
    void changePassword_当账号已禁用_应抛出ACCOUNT_DISABLED() {
        UserAccount account = createDisabledAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.changePassword("password123", "newPwd", encryptor));
        assertEquals("ACCOUNT_DISABLED", ex.getCode());
    }

    // ========== resetPassword ==========

    @Test
    void resetPassword_成功后_应产生PasswordResetEvent() {
        UserAccount account = createActiveAccount();

        account.resetPassword(new Password("newEncrypted"));

        assertEquals(1, account.getDomainEvents().size());
        assertTrue(account.getDomainEvents().get(0) instanceof PasswordResetEvent);
    }

    @Test
    void resetPassword_当新密码为null_应抛出INVALID_NEW_PASSWORD() {
        UserAccount account = createActiveAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.resetPassword(null));
        assertEquals("INVALID_NEW_PASSWORD", ex.getCode());
    }

    @Test
    void resetPassword_当账号已禁用_应抛出ACCOUNT_DISABLED() {
        UserAccount account = createDisabledAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.resetPassword(new Password("newPwd")));
        assertEquals("ACCOUNT_DISABLED", ex.getCode());
    }

    // ========== rebindPhone ==========

    @Test
    void rebindPhone_成功后_应产生PhoneReboundEvent() {
        UserAccount account = createActiveAccount();

        account.rebindPhone(Phone.of("13900139000"));

        assertEquals(1, account.getDomainEvents().size());
        PhoneReboundEvent event = (PhoneReboundEvent) account.getDomainEvents().get(0);
        assertEquals("13800138000", event.getOldPhone());
        assertEquals("13900139000", event.getNewPhone());
    }

    @Test
    void rebindPhone_当新手机号为空_应抛出INVALID_PHONE() {
        UserAccount account = createActiveAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.rebindPhone(Phone.empty()));
        assertEquals("INVALID_PHONE", ex.getCode());
    }

    @Test
    void rebindPhone_当账号已禁用_应抛出ACCOUNT_DISABLED() {
        UserAccount account = createDisabledAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.rebindPhone(Phone.of("13900139000")));
        assertEquals("ACCOUNT_DISABLED", ex.getCode());
    }

    // ========== rebindEmail ==========

    @Test
    void rebindEmail_成功后_应产生EmailReboundEvent() {
        UserAccount account = createActiveAccount();

        account.rebindEmail(Email.of("new@example.com"));

        assertEquals(1, account.getDomainEvents().size());
        EmailReboundEvent event = (EmailReboundEvent) account.getDomainEvents().get(0);
        assertEquals("test@example.com", event.getOldEmail());
        assertEquals("new@example.com", event.getNewEmail());
    }

    @Test
    void rebindEmail_当新邮箱为空_应抛出INVALID_EMAIL() {
        UserAccount account = createActiveAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.rebindEmail(Email.empty()));
        assertEquals("INVALID_EMAIL", ex.getCode());
    }

    // ========== disable ==========

    @Test
    void disable_当ACTIVE_成功后_应产生AccountDisabledEvent() {
        UserAccount account = createActiveAccount();

        account.disable("admin-001", "违规");

        assertEquals(AccountStatus.DISABLED, account.getAccountStatus());
        assertEquals("违规", account.getDisableReason());
        assertEquals(1, account.getDomainEvents().size());
        AccountDisabledEvent event = (AccountDisabledEvent) account.getDomainEvents().get(0);
        assertEquals("admin-001", event.getDisabledBy());
        assertEquals("ACTIVE", event.getPreviousStatus());
    }

    @Test
    void disable_当LOCKED_成功后_应记录之前状态为LOCKED() {
        UserAccount account = createLockedAccount();

        account.disable("admin-001", "违规");

        assertEquals(AccountStatus.DISABLED, account.getAccountStatus());
        AccountDisabledEvent event = (AccountDisabledEvent) account.getDomainEvents().get(0);
        assertEquals("LOCKED", event.getPreviousStatus());
    }

    @Test
    void disable_当已DISABLED_应抛出INVALID_STATUS() {
        UserAccount account = createDisabledAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.disable("admin", "再次禁用"));
        assertEquals("INVALID_STATUS", ex.getCode());
    }

    // ========== enable ==========

    @Test
    void enable_当DISABLED_成功后_应产生AccountEnabledEvent() {
        UserAccount account = createDisabledAccount();

        account.enable("admin-001");

        assertEquals(AccountStatus.ACTIVE, account.getAccountStatus());
        assertNull(account.getDisableReason());
        assertEquals(1, account.getDomainEvents().size());
        AccountEnabledEvent event = (AccountEnabledEvent) account.getDomainEvents().get(0);
        assertEquals("admin-001", event.getEnabledBy());
    }

    @Test
    void enable_当非DISABLED_应抛出INVALID_STATUS() {
        UserAccount account = createActiveAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.enable("admin"));
        assertEquals("INVALID_STATUS", ex.getCode());
    }

    // ========== unlock ==========

    @Test
    void unlock_当LOCKED_成功后_应产生AccountUnlockedEvent() {
        UserAccount account = createLockedAccount();

        account.unlock("admin-001");

        assertEquals(AccountStatus.ACTIVE, account.getAccountStatus());
        assertEquals(0, account.getFailedLoginCount());
        assertEquals(0, account.getLockCount());
        assertNull(account.getLockedUntil());
        AccountUnlockedEvent event = (AccountUnlockedEvent) account.getDomainEvents().get(0);
        assertEquals("admin-001", event.getUnlockedBy());
    }

    @Test
    void unlock_当operatorId为null_unlockedBy应为SYSTEM() {
        UserAccount account = createLockedAccount();

        account.unlock(null);

        AccountUnlockedEvent event = (AccountUnlockedEvent) account.getDomainEvents().get(0);
        assertEquals("SYSTEM", event.getUnlockedBy());
    }

    @Test
    void unlock_当非LOCKED_应抛出INVALID_STATUS() {
        UserAccount account = createActiveAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.unlock("admin"));
        assertEquals("INVALID_STATUS", ex.getCode());
    }

    // ========== lockBySystem ==========

    @Test
    void lockBySystem_当ACTIVE_成功后_应产生AccountLockedEvent() {
        UserAccount account = createActiveAccount();

        account.lockBySystem();

        assertEquals(AccountStatus.LOCKED, account.getAccountStatus());
        assertEquals(5, account.getFailedLoginCount());
        assertNotNull(account.getLockedUntil());
        AccountLockedEvent event = findEvent(account.getDomainEvents(), AccountLockedEvent.class);
        assertNotNull(event);
        assertEquals(1, event.getLockCount());
    }

    @Test
    void lockBySystem_当已DISABLED_应抛出ACCOUNT_DISABLED() {
        UserAccount account = createDisabledAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.lockBySystem());
        assertEquals("ACCOUNT_DISABLED", ex.getCode());
    }

    @Test
    void lockBySystem_当已LOCKED且未过期_应抛出ACCOUNT_ALREADY_LOCKED() {
        UserAccount account = createLockedAccount();

        DomainException ex = assertThrows(DomainException.class,
                () -> account.lockBySystem());
        assertEquals("ACCOUNT_ALREADY_LOCKED", ex.getCode());
    }

    // ========== 不变量测试 ==========

    @Test
    void 不变量_创建后状态始终为ACTIVE() {
        UserAccount account = UserAccount.create(
                new UserId("u1"), new Username("testuser"), new Password("pwd"),
                Email.of("a@b.com"), Phone.empty()
        );
        assertEquals(AccountStatus.ACTIVE, account.getAccountStatus());
    }

    @Test
    void 不变量_禁用后不可操作个人信息() {
        UserAccount account = createDisabledAccount();
        assertThrows(DomainException.class, () -> account.updateProfile("n", "a"));
        assertThrows(DomainException.class, () -> account.changePassword("o", "n", encryptor));
        assertThrows(DomainException.class, () -> account.rebindPhone(Phone.of("13900139000")));
        assertThrows(DomainException.class, () -> account.rebindEmail(Email.of("x@y.com")));
    }
}
