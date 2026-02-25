package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 修改个人信息命令
 */
@Getter
@AllArgsConstructor
public final class UpdateProfileCommand {

    private final String userId;
    private final String nickname;
    private final String avatar;

}
