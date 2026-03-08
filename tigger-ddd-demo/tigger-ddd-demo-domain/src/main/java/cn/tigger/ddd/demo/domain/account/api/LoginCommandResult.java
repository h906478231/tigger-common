package cn.tigger.ddd.demo.domain.account.api;

import java.time.LocalDateTime;

public final class LoginCommandResult {

    private final boolean success;
    private final String userId;
    private final String accountStatus;
    private final LocalDateTime lockedUntil;
    private final String message;

    private LoginCommandResult(boolean success, String userId, String accountStatus, LocalDateTime lockedUntil, String message) {
        this.success = success;
        this.userId = userId;
        this.accountStatus = accountStatus;
        this.lockedUntil = lockedUntil;
        this.message = message;
    }

    public static LoginCommandResult success(String userId, String accountStatus, LocalDateTime lockedUntil, String message) {
        return new LoginCommandResult(true, userId, accountStatus, lockedUntil, message);
    }

    public static LoginCommandResult failure(String userId, String accountStatus, LocalDateTime lockedUntil, String message) {
        return new LoginCommandResult(false, userId, accountStatus, lockedUntil, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getUserId() {
        return userId;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    public String getMessage() {
        return message;
    }
}