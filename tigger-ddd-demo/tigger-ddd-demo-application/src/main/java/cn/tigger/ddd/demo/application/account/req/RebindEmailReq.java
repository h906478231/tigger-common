package cn.tigger.ddd.demo.application.account.req;

public final class RebindEmailReq {

    private final String userId;
    private final String newEmail;
    private final String verificationToken;

    public RebindEmailReq(String userId, String newEmail, String verificationToken) {
        this.userId = userId;
        this.newEmail = newEmail;
        this.verificationToken = verificationToken;
    }

    public String getUserId() { return userId; }
    public String getNewEmail() { return newEmail; }
    public String getVerificationToken() { return verificationToken; }
}