package cn.tigger.ddd.demo.application.account.req;

public final class RebindPhoneReq {

    private final String userId;
    private final String newPhone;
    private final String verificationToken;

    public RebindPhoneReq(String userId, String newPhone, String verificationToken) {
        this.userId = userId;
        this.newPhone = newPhone;
        this.verificationToken = verificationToken;
    }

    public String getUserId() { return userId; }
    public String getNewPhone() { return newPhone; }
    public String getVerificationToken() { return verificationToken; }
}