package cn.tigger.datatransfer.core;

import lombok.Getter;

import java.util.Optional;

/**
 *
 * @author tigger
 * 2024/2/26 11:33
 **/
@Getter
public enum TypeEnum {
    /**
     * 未知
     */
    CREATE(1),
    UPDATE(2),
    DELETE(3),

    ;
    private final Integer code;

    TypeEnum(Integer code) {
        this.code = code;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<TypeEnum> getByCode(Integer code) {
        for (TypeEnum value : values()) {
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
    public static TypeEnum validCode(Integer code) {
        Optional<TypeEnum> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new RuntimeException("异常"));
    }
}
