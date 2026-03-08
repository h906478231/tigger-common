package cn.tigger.ddd.demo.application.account.req;

public final class DisableAccountReq {

    private final String targetUserId;
    private final String reason;
    private final String operatorId;

    public DisableAccountReq(String targetUserId, String reason, String operatorId) {
        this.targetUserId = targetUserId;
        this.reason = reason;
        this.operatorId = operatorId;
    }

    public String getTargetUserId() { return targetUserId; }
    public String getReason() { return reason; }
    public String getOperatorId() { return operatorId; }
}