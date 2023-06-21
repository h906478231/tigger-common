package cn.tigger.im.enums;

import cn.tigger.im.core.exception.ResException;
import lombok.Getter;

import java.util.Optional;

/**
 * 会话状态, 按位设置code值
 *
 * @author tigger
 * 2023/6/8 16:50
 **/
public enum SessionStatus {
    /**
     * 正常
     */
    NORMAL(0),
    /**
     * 置顶
     */
    TOP(1),
    /**
     * 免打扰
     */
    DISTURB(2),
    ;
    @Getter
    private final Integer code;

    SessionStatus(Integer code) {
        this.code = code;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<SessionStatus> getByCode(Integer code) {
        for (SessionStatus value : values()) {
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
    public static SessionStatus validCode(Integer code) {
        Optional<SessionStatus> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new ResException("会话状态异常"));
    }

    public static boolean isTop(Integer status) {
        return (status & TOP.code) != 0;
    }

    public static boolean isDisturb(Integer status) {
        return (status & DISTURB.code) != 0;
    }
}
