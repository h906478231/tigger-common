package cn.tigger.ddd.demo.application.common.dto;

public final class VerificationTokenDTO {

    private final String verificationToken;
    private final String purpose;

    public VerificationTokenDTO(String verificationToken, String purpose) {
        this.verificationToken = verificationToken;
        this.purpose = purpose;
    }

    public String getVerificationToken() {
        return verificationToken;
    }

    public String getPurpose() {
        return purpose;
    }
}