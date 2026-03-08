package cn.tigger.ddd.demo.domain.account.model;

/**
 * 账号状态枚举
 */
public enum AccountStatus {

    /** 正常 */
    ACTIVE,

    /** 已禁用 */
    DISABLED,

    /** 已锁定 */
    LOCKED
}
