package cn.tigger.ddd.demo.application.user.req;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpdateProfileReq {
    private final String userId;
    private final String nickname;
    private final String avatar;
}
