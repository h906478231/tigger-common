package cn.tigger.ddd.demo.domain.verification.model;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 验证凭证值对象
 * <p>验证码校验通过后生成的一次性凭证，供下游命令（注册、重置密码等）使用</p>
 */
@Getter
public class VerificationToken {

    /** 凭证令牌 */
    private final String token;

    /** 验证目标（邮箱或手机号） */
    private final String target;

    /** 验证用途 */
    private final CodePurpose purpose;

    /** 凭证过期时间 */
    private final LocalDateTime expireAt;

    public VerificationToken(String target, CodePurpose purpose, int expireMinutes) {
        this.token = UUID.randomUUID().toString();
        this.target = target;
        this.purpose = purpose;
        this.expireAt = LocalDateTime.now().plusMinutes(expireMinutes);
    }

    /**
     * 判断凭证是否已过期
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expireAt);
    }
}
