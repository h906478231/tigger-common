package cn.tigger.ddd.demo.application.common.dto;

import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 验证凭证返回对象
 */
@Getter
@AllArgsConstructor
public class VerificationTokenDTO {

    private final String token;
    private final String target;
    private final CodePurpose purpose;
    private final LocalDateTime expireAt;
}
