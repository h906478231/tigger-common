package cn.tigger.im.enums;

import cn.tigger.im.core.exception.ResException;
import lombok.Getter;

import java.util.Optional;

/**
 * 会话类型
 *
 * @author tigger
 * 2023/6/8 19:32
 **/
public enum SessionType {
    /**
     * 好友
     */
    FRIEND(1),
    /**
     * 群聊
     */
    CHAT_ROOM(2),
    ;
    @Getter
    private final Integer code;

    SessionType(Integer code) {
        this.code = code;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<SessionType> getByCode(Integer code) {
        for (SessionType value : values()) {
            if (value.code.equals(code)) {
                return Optional.of(value);
            }
        }
        return Optional.empty();
    }

    /**
     * 校验or 返回
     *
     * @param code code
     * @return 枚举
     */
    public static SessionType validCode(Integer code) {
        Optional<SessionType> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new ResException("会话类型异常"));
    }
}
