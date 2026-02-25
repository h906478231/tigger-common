package cn.tigger.ddd.demo.domain.verification.model;

import cn.tigger.ddd.demo.domain.shared.Identifier;

/**
 * 验证码聚合标识
 */
public class VerificationCodeId extends Identifier<String> {

    public VerificationCodeId(String value) {
        super(value);
    }
}
