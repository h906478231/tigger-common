package cn.tigger.ddd.demo.application.account.req;

public final class UnlockAccountReq {

    private final String userId;
    private final String operatorId;

    public UnlockAccountReq(String userId, String operatorId) {
        this.userId = userId;
        this.operatorId = operatorId;
    }

    public String getUserId() { return userId; }
    public String getOperatorId() { return operatorId; }
}