package cn.tigger.im.common;

import cn.tigger.im.core.exception.ResException;
import lombok.Getter;

import java.util.Optional;

/**
 * true or false
 *
 * @author tigger
 * 2023/6/8 20:20
 **/
public enum BooleanFlag {
    /**
     * 未知
     */
    TRUE(1),
    FALSE(0),
    ;
    @Getter
    private final Integer code;

    BooleanFlag(Integer code) {
        this.code = code;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<BooleanFlag> getByCode(Integer code) {
        for (BooleanFlag value : values()) {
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
    public static BooleanFlag validCode(Integer code) {
        Optional<BooleanFlag> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new ResException("true or false 异常"));
    }
}
