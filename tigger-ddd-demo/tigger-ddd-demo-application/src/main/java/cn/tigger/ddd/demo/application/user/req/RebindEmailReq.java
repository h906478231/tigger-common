package cn.tigger.ddd.demo.application.user.req;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RebindEmailReq {
    private final String userId;
    private final String newEmail;
    private final String verificationToken;
}
