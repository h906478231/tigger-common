package cn.tigger.ddd.demo.domain.verification.model;

/**
 * 验证码用途枚举
 */
public enum CodePurpose {

    /** 注册 */
    REGISTER,

    /** 重置密码 */
    RESET_PASSWORD,

    /** 换绑手机号 */
    REBIND_PHONE,

    /** 换绑邮箱 */
    REBIND_EMAIL
}
