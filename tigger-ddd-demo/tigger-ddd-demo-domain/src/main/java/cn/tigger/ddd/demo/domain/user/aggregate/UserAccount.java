package cn.tigger.ddd.demo.domain.user.aggregate;

import cn.tigger.ddd.demo.domain.shared.AggregateRoot;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.event.AccountDisabledEvent;
import cn.tigger.ddd.demo.domain.user.event.AccountEnabledEvent;
import cn.tigger.ddd.demo.domain.user.event.AccountLockedEvent;
import cn.tigger.ddd.demo.domain.user.event.AccountLoggedInEvent;
import cn.tigger.ddd.demo.domain.user.event.AccountLoggedOutEvent;
import cn.tigger.ddd.demo.domain.user.event.AccountRegisteredEvent;
import cn.tigger.ddd.demo.domain.user.event.AccountUnlockedEvent;
import cn.tigger.ddd.demo.domain.user.event.EmailReboundEvent;
import cn.tigger.ddd.demo.domain.user.event.LoginFailedEvent;
import cn.tigger.ddd.demo.domain.user.event.PasswordChangedEvent;
import cn.tigger.ddd.demo.domain.user.event.PasswordResetEvent;
import cn.tigger.ddd.demo.domain.user.event.PhoneReboundEvent;
import cn.tigger.ddd.demo.domain.user.event.ProfileUpdatedEvent;
import cn.tigger.ddd.demo.domain.user.model.AccountStatus;
import cn.tigger.ddd.demo.domain.user.model.Email;
import cn.tigger.ddd.demo.domain.user.model.Password;
import cn.tigger.ddd.demo.domain.user.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.user.model.Phone;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.model.Username;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 用户账号聚合根
 */
@Getter
public class UserAccount extends AggregateRoot<UserId> {

    private Username username;
    private Password password;
    private Email email;
    private Phone phone;
    private String nickname;
    private String avatar;
    private AccountStatus accountStatus;
    private String disableReason;
    private int failedLoginCount;
    private int lockCount;
    private LocalDateTime lockedUntil;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private UserAccount() {
    }

    public static UserAccount create(UserId id, Username username, Password password, Email email, Phone phone) {
        if (id == null || username == null || password == null) {
            throw new IllegalArgumentException("id, username, password must not be null");
        }
        Email actualEmail = email == null ? Email.empty() : email;
        Phone actualPhone = phone == null ? Phone.empty() : phone;
        if (actualEmail.isEmpty() && actualPhone.isEmpty()) {
            throw new DomainException("CONTACT_REQUIRED", "Email or phone must be provided");
        }

        UserAccount account = new UserAccount();
        LocalDateTime now = LocalDateTime.now();
        account.setId(id);
        account.username = username;
        account.password = password;
        account.email = actualEmail;
        account.phone = actualPhone;
        account.accountStatus = AccountStatus.ACTIVE;
        account.failedLoginCount = 0;
        account.lockCount = 0;
        account.createdAt = now;
        account.updatedAt = now;
        account.registerEvent(new AccountRegisteredEvent(
                id.getValue(),
                username.getValue(),
                actualEmail.getValue(),
                actualPhone.getValue(),
                now
        ));
        return account;
    }

    public void login(String rawPassword, PasswordEncryptor encryptor) {
        if (accountStatus == AccountStatus.DISABLED) {
            throw new DomainException("ACCOUNT_DISABLED", "Account is disabled");
        }
        LocalDateTime now = LocalDateTime.now();
        if (accountStatus == AccountStatus.LOCKED) {
            if (lockedUntil != null && lockedUntil.isAfter(now)) {
                throw new DomainException("ACCOUNT_LOCKED", "Account is locked");
            }
            unlock(null);
            now = LocalDateTime.now();
        }
        if (!password.matches(rawPassword, encryptor)) {
            failedLoginCount++;
            updatedAt = now;
            registerEvent(new LoginFailedEvent(getId().getValue(), now, failedLoginCount));
            if (failedLoginCount >= 5) {
                lockAccount();
            }
            throw new DomainException("INVALID_PASSWORD", "Password is incorrect");
        }
        failedLoginCount = 0;
        lockCount = 0;
        lockedUntil = null;
        accountStatus = AccountStatus.ACTIVE;
        updatedAt = now;
        registerEvent(new AccountLoggedInEvent(getId().getValue(), now));
    }

    public void logout() {
        LocalDateTime now = LocalDateTime.now();
        updatedAt = now;
        registerEvent(new AccountLoggedOutEvent(getId().getValue(), now));
    }

    public void updateProfile(String nickname, String avatar) {
        assertNotDisabledOrLocked();
        LocalDateTime now = LocalDateTime.now();
        this.nickname = nickname;
        this.avatar = avatar;
        this.updatedAt = now;
        registerEvent(new ProfileUpdatedEvent(getId().getValue(), nickname, avatar, now));
    }

    public void changePassword(String oldPassword, String newPassword, PasswordEncryptor encryptor) {
        assertNotDisabledOrLocked();
        if (!password.matches(oldPassword, encryptor)) {
            throw new DomainException("INVALID_PASSWORD", "Old password is incorrect");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new DomainException("INVALID_NEW_PASSWORD", "New password must not be blank");
        }
        LocalDateTime now = LocalDateTime.now();
        this.password = new Password(encryptor.encrypt(newPassword));
        this.updatedAt = now;
        registerEvent(new PasswordChangedEvent(getId().getValue(), now));
    }

    public void resetPassword(Password newPassword) {
        assertNotDisabled();
        if (newPassword == null) {
            throw new DomainException("INVALID_NEW_PASSWORD", "New password must not be null");
        }
        LocalDateTime now = LocalDateTime.now();
        this.password = newPassword;
        this.updatedAt = now;
        registerEvent(new PasswordResetEvent(getId().getValue(), now));
    }

    public void rebindPhone(Phone newPhone) {
        assertNotDisabledOrLocked();
        if (newPhone == null || newPhone.isEmpty()) {
            throw new DomainException("INVALID_PHONE", "New phone must not be empty");
        }
        LocalDateTime now = LocalDateTime.now();
        String oldPhone = this.phone == null ? null : this.phone.getValue();
        this.phone = newPhone;
        this.updatedAt = now;
        registerEvent(new PhoneReboundEvent(getId().getValue(), oldPhone, newPhone.getValue(), now));
    }

    public void rebindEmail(Email newEmail) {
        assertNotDisabledOrLocked();
        if (newEmail == null || newEmail.isEmpty()) {
            throw new DomainException("INVALID_EMAIL", "New email must not be empty");
        }
        LocalDateTime now = LocalDateTime.now();
        String oldEmail = this.email == null ? null : this.email.getValue();
        this.email = newEmail;
        this.updatedAt = now;
        registerEvent(new EmailReboundEvent(getId().getValue(), oldEmail, newEmail.getValue(), now));
    }

    public void disable(String operatorId, String reason) {
        if (accountStatus != AccountStatus.ACTIVE && accountStatus != AccountStatus.LOCKED) {
            throw new DomainException("INVALID_STATUS", "Only ACTIVE or LOCKED account can be disabled");
        }
        LocalDateTime now = LocalDateTime.now();
        String previousStatus = accountStatus.name();
        accountStatus = AccountStatus.DISABLED;
        disableReason = reason;
        updatedAt = now;
        registerEvent(new AccountDisabledEvent(getId().getValue(), operatorId, reason, previousStatus, now));
    }

    public void enable(String operatorId) {
        if (accountStatus != AccountStatus.DISABLED) {
            throw new DomainException("INVALID_STATUS", "Only DISABLED account can be enabled");
        }
        LocalDateTime now = LocalDateTime.now();
        if (lockedUntil != null && lockedUntil.isAfter(now)) {
            accountStatus = AccountStatus.LOCKED;
        } else {
            accountStatus = AccountStatus.ACTIVE;
        }
        disableReason = null;
        updatedAt = now;
        registerEvent(new AccountEnabledEvent(getId().getValue(), operatorId, accountStatus.name(), now));
    }

    public void unlock(String operatorId) {
        if (accountStatus != AccountStatus.LOCKED) {
            throw new DomainException("INVALID_STATUS", "Only LOCKED account can be unlocked");
        }
        LocalDateTime now = LocalDateTime.now();
        accountStatus = AccountStatus.ACTIVE;
        lockCount = 0;
        failedLoginCount = 0;
        lockedUntil = null;
        updatedAt = now;
        String unlockedBy = operatorId == null ? "SYSTEM" : operatorId;
        registerEvent(new AccountUnlockedEvent(getId().getValue(), now, unlockedBy));
    }

    /**
     * 系统锁定账号
     */
    public void lockBySystem() {
        if (accountStatus == AccountStatus.DISABLED) {
            throw new DomainException("ACCOUNT_DISABLED", "Account is disabled");
        }
        if (accountStatus == AccountStatus.LOCKED && lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now())) {
            throw new DomainException("ACCOUNT_ALREADY_LOCKED", "Account is already locked");
        }
        failedLoginCount = 5;
        lockAccount();
    }

    private void assertActive() {
        if (accountStatus != AccountStatus.ACTIVE) {
            throw new DomainException("ACCOUNT_NOT_ACTIVE", "Account is not active");
        }
    }

    private void assertNotDisabledOrLocked() {
        if (accountStatus == AccountStatus.DISABLED) {
            throw new DomainException("ACCOUNT_DISABLED", "Account is disabled");
        }
        if (accountStatus == AccountStatus.LOCKED) {
            throw new DomainException("ACCOUNT_LOCKED", "Account is locked");
        }
    }

    private void assertNotDisabled() {
        if (accountStatus == AccountStatus.DISABLED) {
            throw new DomainException("ACCOUNT_DISABLED", "Account is disabled");
        }
    }

    private void lockAccount() {
        LocalDateTime now = LocalDateTime.now();
        lockCount++;
        lockedUntil = now.plusMinutes((long) lockCount * 5L);
        accountStatus = AccountStatus.LOCKED;
        updatedAt = now;
        registerEvent(new AccountLockedEvent(getId().getValue(), now, lockedUntil, lockCount));
    }
}
