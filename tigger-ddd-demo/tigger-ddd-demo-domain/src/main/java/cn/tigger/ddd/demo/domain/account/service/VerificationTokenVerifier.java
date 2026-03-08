package cn.tigger.ddd.demo.domain.account.service;

import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTokenValue;

public interface VerificationTokenVerifier {

    void verify(VerificationTokenValue token, VerificationTarget target, CodePurpose expectedPurpose);
}