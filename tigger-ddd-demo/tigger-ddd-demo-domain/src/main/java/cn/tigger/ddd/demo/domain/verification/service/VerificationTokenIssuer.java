package cn.tigger.ddd.demo.domain.verification.service;

import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;

public interface VerificationTokenIssuer {

    VerificationToken issue(VerificationTarget target, CodePurpose purpose);
}
