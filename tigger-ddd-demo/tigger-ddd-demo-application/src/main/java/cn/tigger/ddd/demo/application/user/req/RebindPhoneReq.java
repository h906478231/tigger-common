package cn.tigger.ddd.demo.application.user.req;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RebindPhoneReq {
    private final String userId;
    private final String newPhone;
    private final String verificationToken;
}
