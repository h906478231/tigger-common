package cn.tigger.ddd.demo.domain.verification.repository;

import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;

import java.util.Optional;

public interface VerificationCodeRepository {

    void save(VerificationCode verificationCode);

    Optional<VerificationCode> findById(VerificationCodeId id);

    Optional<VerificationCode> findLatestByTargetAndPurpose(VerificationTarget target, CodePurpose purpose);
}