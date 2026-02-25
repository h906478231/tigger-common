package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 登出命令
 */
@Getter
@AllArgsConstructor
public final class LogoutCommand {

    private final String userId;

}
