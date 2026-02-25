package cn.tigger.ddd.demo.domain.user.service;

/**
 * 验证码校验器
 */
public interface VerificationTokenVerifier {

    void verify(String token, String target, String expectedPurpose);
}
