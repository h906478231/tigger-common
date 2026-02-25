package cn.tigger.ddd.demo.domain.verification.aggregate;

import cn.tigger.ddd.demo.domain.shared.AggregateRoot;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeExpiredEvent;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeSentEvent;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeVerifiedEvent;
import cn.tigger.ddd.demo.domain.verification.model.Channel;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.CodeStatus;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 验证码聚合根
 * <p>管理验证码的完整生命周期：创建、校验、过期</p>
 */
@Getter
public class VerificationCode extends AggregateRoot<VerificationCodeId> {

    /** 验证目标（邮箱或手机号） */
    private String target;

    /** 验证码值 */
    private String code;

    /** 验证用途 */
    private CodePurpose purpose;

    /** 发送渠道 */
    private Channel channel;

    /** 验证码状态 */
    private CodeStatus status;

    /** 过期时间 */
    private LocalDateTime expireAt;

    /** 创建时间 */
    private LocalDateTime createdAt;

    private VerificationCode() {
    }

    /**
     * 工厂方法：创建验证码
     *
     * @param id            验证码ID
     * @param target        验证目标
     * @param code          验证码值
     * @param purpose       用途
     * @param channel       发送渠道
     * @param expireSeconds 有效期（秒）
     * @return 验证码聚合
     */
    public static VerificationCode create(VerificationCodeId id, String target, String code,
                                          CodePurpose purpose, Channel channel, int expireSeconds) {
        VerificationCode vc = new VerificationCode();
        vc.setId(id);
        vc.target = target;
        vc.code = code;
        vc.purpose = purpose;
        vc.channel = channel;
        vc.status = CodeStatus.PENDING;
        vc.expireAt = LocalDateTime.now().plusSeconds(expireSeconds);
        vc.createdAt = LocalDateTime.now();

        vc.registerEvent(new VerificationCodeSentEvent(
                id.getValue(), target, purpose.name(), channel.name(), vc.expireAt));
        return vc;
    }

    /**
     * 校验验证码
     *
     * @param inputCode 用户输入的验证码
     * @return 验证凭证
     */
    public VerificationToken verify(String inputCode) {
        if (this.status != CodeStatus.PENDING) {
            throw new DomainException("CODE_NOT_PENDING", "验证码状态不可用");
        }
        if (LocalDateTime.now().isAfter(this.expireAt)) {
            this.status = CodeStatus.EXPIRED;
            registerEvent(new VerificationCodeExpiredEvent(getId().getValue(), LocalDateTime.now()));
            throw new DomainException("CODE_EXPIRED", "验证码已过期");
        }
        if (!this.code.equals(inputCode)) {
            throw new DomainException("CODE_MISMATCH", "验证码不正确");
        }

        this.status = CodeStatus.VERIFIED;
        VerificationToken token = new VerificationToken(this.target, this.purpose, 30);

        registerEvent(new VerificationCodeVerifiedEvent(
                getId().getValue(), this.target, this.purpose.name(), token.getToken()));
        return token;
    }

    /**
     * 标记验证码过期
     */
    public void markExpired() {
        if (this.status == CodeStatus.PENDING) {
            this.status = CodeStatus.EXPIRED;
            registerEvent(new VerificationCodeExpiredEvent(getId().getValue(), LocalDateTime.now()));
        }
    }
}
