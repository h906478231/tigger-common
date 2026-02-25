package cn.tigger.ddd.demo.domain.user.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 失效会话命令（预留）
 */
@Getter
@AllArgsConstructor
public final class InvalidateSessionCommand {

    private final String userId;
    private final String reason;
}
