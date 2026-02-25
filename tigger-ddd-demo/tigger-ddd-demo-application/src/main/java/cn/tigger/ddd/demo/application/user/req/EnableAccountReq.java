package cn.tigger.ddd.demo.application.user.req;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EnableAccountReq {
    private final String targetUserId;
    private final String operatorId;
}
