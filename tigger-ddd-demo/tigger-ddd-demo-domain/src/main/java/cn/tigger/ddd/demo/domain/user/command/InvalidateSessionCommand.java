package cn.tigger.ddd.demo.domain.user.command;

import org.springframework.stereotype.Component;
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

    /**
     * 会话失效命令处理器（预留）
     */
    @Component
    @AllArgsConstructor
    public static class Handler {

        /**
         * 处理命令
         *
         * @param command 命令
         */
        public void handle(InvalidateSessionCommand command) {
            // 预留：当前无会话模型，仅保留命令处理入口
        }
    }
}
