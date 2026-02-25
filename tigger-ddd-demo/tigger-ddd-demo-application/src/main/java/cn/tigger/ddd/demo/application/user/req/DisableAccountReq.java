package cn.tigger.ddd.demo.application.user.req;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DisableAccountReq {
    private final String targetUserId;
    private final String reason;
    private final String operatorId;
}
