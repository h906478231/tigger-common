package cn.tigger.ddd.demo.domain.verification.model;

/**
 * 验证码状态枚举
 */
public enum CodeStatus {

    /** 待验证 */
    PENDING,

    /** 已验证 */
    VERIFIED,

    /** 已过期 */
    EXPIRED
}
