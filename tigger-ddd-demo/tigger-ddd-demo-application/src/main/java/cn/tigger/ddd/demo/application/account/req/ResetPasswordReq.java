package cn.tigger.ddd.demo.application.account.req;

public final class ResetPasswordReq {

    private final String username;
    private final String newPassword;
    private final String verificationToken;

    public ResetPasswordReq(String username, String newPassword, String verificationToken) {
        this.username = username;
        this.newPassword = newPassword;
        this.verificationToken = verificationToken;
    }

    public String getUsername() { return username; }
    public String getNewPassword() { return newPassword; }
    public String getVerificationToken() { return verificationToken; }
}