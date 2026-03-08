package cn.tigger.ddd.demo.application.account.req;

public final class EnableAccountReq {

    private final String targetUserId;
    private final String operatorId;

    public EnableAccountReq(String targetUserId, String operatorId) {
        this.targetUserId = targetUserId;
        this.operatorId = operatorId;
    }

    public String getTargetUserId() { return targetUserId; }
    public String getOperatorId() { return operatorId; }
}