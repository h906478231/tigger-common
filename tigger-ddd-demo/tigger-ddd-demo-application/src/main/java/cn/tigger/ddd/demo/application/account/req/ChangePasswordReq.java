package cn.tigger.ddd.demo.application.account.req;

public final class ChangePasswordReq {

    private final String userId;
    private final String oldPassword;
    private final String newPassword;

    public ChangePasswordReq(String userId, String oldPassword, String newPassword) {
        this.userId = userId;
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
    }

    public String getUserId() { return userId; }
    public String getOldPassword() { return oldPassword; }
    public String getNewPassword() { return newPassword; }
}