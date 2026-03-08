package cn.tigger.ddd.demo.application.common.dto;

import cn.tigger.ddd.demo.domain.account.api.LoginCommandResult;

public final class LoginResultDTO {

    private final boolean success;
    private final String userId;
    private final String accountStatus;
    private final String lockedUntil;
    private final String message;

    public LoginResultDTO(boolean success, String userId, String accountStatus, String lockedUntil, String message) {
        this.success = success;
        this.userId = userId;
        this.accountStatus = accountStatus;
        this.lockedUntil = lockedUntil;
        this.message = message;
    }

    public static LoginResultDTO from(LoginCommandResult result) {
        return new LoginResultDTO(
                result.isSuccess(),
                result.getUserId(),
                result.getAccountStatus(),
                result.getLockedUntil() == null ? null : result.getLockedUntil().toString(),
                result.getMessage()
        );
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

    public String getLockedUntil() {
        return lockedUntil;
    }

    public String getMessage() {
        return message;
    }
}