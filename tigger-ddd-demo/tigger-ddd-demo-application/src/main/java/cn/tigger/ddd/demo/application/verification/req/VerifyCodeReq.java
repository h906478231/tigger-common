package cn.tigger.ddd.demo.application.verification.req;

import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VerifyCodeReq {
    private final String target;
    private final String code;
    private final CodePurpose purpose;
}
