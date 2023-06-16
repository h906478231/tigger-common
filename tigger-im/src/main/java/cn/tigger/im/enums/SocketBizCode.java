package cn.tigger.im.enums;

import cn.tigger.im.core.exception.ResException;
import lombok.Getter;

import java.util.Optional;

/**
 * socketBizCode
 *
 * @author tigger
 * 2023/6/16 10:40
 **/
public enum SocketBizCode {
    /**
     * 未知
     */
    UN_KNOWN(1),
    ;
    @Getter
    private final Integer code;

    SocketBizCode(Integer code) {
        this.code = code;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<SocketBizCode> getByCode(Integer code) {
        for (SocketBizCode value : values()) {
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
    public static SocketBizCode validCode(Integer code) {
        Optional<SocketBizCode> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new ResException("socketBizCode异常"));
    }
}
