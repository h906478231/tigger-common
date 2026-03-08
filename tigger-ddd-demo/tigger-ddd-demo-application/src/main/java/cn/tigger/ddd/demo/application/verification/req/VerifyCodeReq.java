package cn.tigger.ddd.demo.application.verification.req;

public final class VerifyCodeReq {

    private final String target;
    private final String code;
    private final String purpose;

    public VerifyCodeReq(String target, String code, String purpose) {
        this.target = target;
        this.code = code;
        this.purpose = purpose;
    }

    public String getTarget() {
        return target;
    }

    public String getCode() {
        return code;
    }

    public String getPurpose() {
        return purpose;
    }
}