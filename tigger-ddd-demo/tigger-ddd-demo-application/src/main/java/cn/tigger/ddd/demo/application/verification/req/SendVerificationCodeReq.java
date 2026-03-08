package cn.tigger.ddd.demo.application.verification.req;

public final class SendVerificationCodeReq {

    private final String target;
    private final String purpose;
    private final String channel;

    public SendVerificationCodeReq(String target, String purpose, String channel) {
        this.target = target;
        this.purpose = purpose;
        this.channel = channel;
    }

    public String getTarget() {
        return target;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getChannel() {
        return channel;
    }
}