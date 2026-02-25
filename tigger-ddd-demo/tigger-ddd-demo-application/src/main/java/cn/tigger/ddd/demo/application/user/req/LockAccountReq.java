package cn.tigger.ddd.demo.application.user.req;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LockAccountReq {
    private final String userId;
}
