package cn.tigger.ddd.demo.domain.verification.repository;

import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;

import java.util.Optional;

/**
 * 验证码仓储接口
 * <p>定义在领域层，具体实现在基础设施层</p>
 */
public interface VerificationCodeRepository {

    /**
     * 保存验证码聚合
     */
    void save(VerificationCode verificationCode);

    /**
     * 根据ID查找验证码
     */
    Optional<VerificationCode> findById(VerificationCodeId id);

    /**
     * 查找指定目标和用途的最新验证码
     */
    Optional<VerificationCode> findLatestByTargetAndPurpose(String target, CodePurpose purpose);
}
