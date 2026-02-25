package cn.tigger.ddd.demo.application.user.req;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ResetPasswordReq {
    private final String username;
    private final String newPassword;
    private final String verificationToken;
}
