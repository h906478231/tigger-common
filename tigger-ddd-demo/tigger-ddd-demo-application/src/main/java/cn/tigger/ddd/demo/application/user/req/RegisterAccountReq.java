package cn.tigger.ddd.demo.application.user.req;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterAccountReq {
    private final String username;
    private final String password;
    private final String email;
    private final String phone;
    private final String verificationToken;
}
