package cn.tigger.ddd.demo.application.account.req;

public final class LogoutReq {

    private final String userId;

    public LogoutReq(String userId) {
        this.userId = userId;
    }

    public String getUserId() { return userId; }
}