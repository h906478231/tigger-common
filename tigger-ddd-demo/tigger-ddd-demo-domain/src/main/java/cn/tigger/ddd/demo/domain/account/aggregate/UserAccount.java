package cn.tigger.ddd.demo.domain.account.aggregate;

import cn.tigger.ddd.demo.domain.account.event.AccountDisabledEvent;
import cn.tigger.ddd.demo.domain.account.event.AccountEnabledEvent;
import cn.tigger.ddd.demo.domain.account.event.AccountLockedEvent;
import cn.tigger.ddd.demo.domain.account.event.AccountLoggedInEvent;
import cn.tigger.ddd.demo.domain.account.event.AccountLoggedOutEvent;
import cn.tigger.ddd.demo.domain.account.event.AccountRegisteredEvent;
import cn.tigger.ddd.demo.domain.account.event.AccountUnlockedEvent;
import cn.tigger.ddd.demo.domain.account.event.EmailReboundEvent;
import cn.tigger.ddd.demo.domain.account.event.LoginFailedEvent;
import cn.tigger.ddd.demo.domain.account.event.PasswordChangedEvent;
import cn.tigger.ddd.demo.domain.account.event.PasswordResetEvent;
import cn.tigger.ddd.demo.domain.account.event.PhoneReboundEvent;
import cn.tigger.ddd.demo.domain.account.event.ProfileUpdatedEvent;
import cn.tigger.ddd.demo.domain.account.model.AccountStatus;
import cn.tigger.ddd.demo.domain.account.model.AvatarUrl;
import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.EncryptedPassword;
import cn.tigger.ddd.demo.domain.account.model.Nickname;
import cn.tigger.ddd.demo.domain.account.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.domain.account.model.PlainPassword;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.model.Username;
import cn.tigger.ddd.demo.domain.shared.AggregateRoot;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class UserAccount extends AggregateRoot<UserId> {

    private Username username;
    private EncryptedPassword password;
    private Email email;
    private Phone phone;
    private Nickname nickname;
    private AvatarUrl avatar;
    private AccountStatus accountStatus;
    private String disableReason;
    private int failedLoginCount;
    private int lockCount;
    private LocalDateTime lockedUntil;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;
    private LocalDateTime lastLogoutAt;

    private UserAccount() {
    }

    public static UserAccount create(UserId id, Username username, EncryptedPassword password, Email email, Phone phone) {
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
        account.nickname = Nickname.empty();
        account.avatar = AvatarUrl.empty();
        account.accountStatus = AccountStatus.ACTIVE;
        account.failedLoginCount = 0;
        account.lockCount = 0;
        account.createdAt = now;
        account.updatedAt = now;
        account.registerEvent(new AccountRegisteredEvent(
                id,
                username,
                actualEmail.isEmpty() ? null : actualEmail,
                actualPhone.isEmpty() ? null : actualPhone,
                now
        ));
        return account;
    }

    public void login(PlainPassword rawPassword, PasswordEncryptor encryptor) {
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
            registerEvent(new LoginFailedEvent(getId(), username, failedLoginCount, now));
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
        lastLoginAt = now;
        registerEvent(new AccountLoggedInEvent(getId(), username, now));
    }

    public void logout() {
        LocalDateTime now = LocalDateTime.now();
        updatedAt = now;
        lastLogoutAt = now;
        registerEvent(new AccountLoggedOutEvent(getId(), now));
    }

    public void updateProfile(Nickname nickname, AvatarUrl avatar) {
        assertNotDisabledOrLocked();
        LocalDateTime now = LocalDateTime.now();
        this.nickname = nickname == null ? Nickname.empty() : nickname;
        this.avatar = avatar == null ? AvatarUrl.empty() : avatar;
        this.updatedAt = now;
        registerEvent(new ProfileUpdatedEvent(
                getId(),
                this.nickname.isEmpty() ? null : this.nickname,
                this.avatar.isEmpty() ? null : this.avatar,
                now
        ));
    }

    public void changePassword(PlainPassword oldPassword, PlainPassword newPassword, PasswordEncryptor encryptor) {
        assertNotDisabledOrLocked();
        if (!password.matches(oldPassword, encryptor)) {
            throw new DomainException("INVALID_PASSWORD", "Old password is incorrect");
        }
        LocalDateTime now = LocalDateTime.now();
        this.password = EncryptedPassword.fromRaw(newPassword, encryptor);
        this.updatedAt = now;
        registerEvent(new PasswordChangedEvent(getId(), now));
    }

    public void resetPassword(EncryptedPassword newPassword) {
        assertNotDisabled();
        if (newPassword == null) {
            throw new DomainException("INVALID_NEW_PASSWORD", "New password must not be null");
        }
        LocalDateTime now = LocalDateTime.now();
        this.password = newPassword;
        this.updatedAt = now;
        registerEvent(new PasswordResetEvent(getId(), now));
    }

    public void rebindPhone(Phone newPhone) {
        assertNotDisabledOrLocked();
        if (newPhone == null || newPhone.isEmpty()) {
            throw new DomainException("INVALID_PHONE", "New phone must not be empty");
        }
        LocalDateTime now = LocalDateTime.now();
        this.phone = newPhone;
        this.updatedAt = now;
        registerEvent(new PhoneReboundEvent(getId(), newPhone, now));
    }

    public void rebindEmail(Email newEmail) {
        assertNotDisabledOrLocked();
        if (newEmail == null || newEmail.isEmpty()) {
            throw new DomainException("INVALID_EMAIL", "New email must not be empty");
        }
        LocalDateTime now = LocalDateTime.now();
        this.email = newEmail;
        this.updatedAt = now;
        registerEvent(new EmailReboundEvent(getId(), newEmail, now));
    }

    public void disable(UserId operatorId, String reason) {
        if (accountStatus != AccountStatus.ACTIVE && accountStatus != AccountStatus.LOCKED) {
            throw new DomainException("INVALID_STATUS", "Only ACTIVE or LOCKED account can be disabled");
        }
        if (operatorId == null) {
            throw new DomainException("OPERATOR_REQUIRED", "Operator id is required");
        }
        LocalDateTime now = LocalDateTime.now();
        accountStatus = AccountStatus.DISABLED;
        disableReason = reason;
        updatedAt = now;
        registerEvent(new AccountDisabledEvent(getId(), reason, operatorId, now));
    }

    public void enable(UserId operatorId) {
        if (accountStatus != AccountStatus.DISABLED) {
            throw new DomainException("INVALID_STATUS", "Only DISABLED account can be enabled");
        }
        if (operatorId == null) {
            throw new DomainException("OPERATOR_REQUIRED", "Operator id is required");
        }
        LocalDateTime now = LocalDateTime.now();
        if (lockedUntil != null && lockedUntil.isAfter(now)) {
            accountStatus = AccountStatus.LOCKED;
        } else {
            accountStatus = AccountStatus.ACTIVE;
        }
        disableReason = null;
        updatedAt = now;
        registerEvent(new AccountEnabledEvent(getId(), operatorId, accountStatus, now));
    }

    public void unlock(UserId operatorId) {
        if (accountStatus != AccountStatus.LOCKED) {
            throw new DomainException("INVALID_STATUS", "Only LOCKED account can be unlocked");
        }
        LocalDateTime now = LocalDateTime.now();
        accountStatus = AccountStatus.ACTIVE;
        lockCount = 0;
        failedLoginCount = 0;
        lockedUntil = null;
        updatedAt = now;
        registerEvent(new AccountUnlockedEvent(getId(), operatorId, now));
    }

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
        registerEvent(new AccountLockedEvent(getId(), lockCount, lockedUntil, now));
    }
}