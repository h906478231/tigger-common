package cn.tigger.ddd.demo.domain.verification.service;

import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;

/**
 * 验证码发送频率限制策略
 * <p>定义在领域层，具体实现在基础设施层。校验同一 target+purpose 的发送间隔</p>
 */
public interface VerificationCodeThrottlePolicy {

    /**
     * 检查是否允许发送验证码
     * <p>如果发送间隔不足，抛出 DomainException</p>
     *
     * @param target  验证目标（邮箱或手机号）
     * @param purpose 验证用途
     */
    void checkSendable(String target, CodePurpose purpose);
}
