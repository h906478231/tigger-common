package cn.tigger.ddd.demo.application.verification.req;

import cn.tigger.ddd.demo.domain.verification.model.Channel;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SendVerificationCodeReq {
    private final String target;
    private final CodePurpose purpose;
    private final Channel channel;
}
