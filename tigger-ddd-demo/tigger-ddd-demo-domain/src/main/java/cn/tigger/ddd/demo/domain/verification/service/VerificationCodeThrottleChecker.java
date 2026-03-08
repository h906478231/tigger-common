package cn.tigger.ddd.demo.domain.verification.service;

import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;

public interface VerificationCodeThrottleChecker {

    void checkSendable(VerificationTarget target, CodePurpose purpose);
}
