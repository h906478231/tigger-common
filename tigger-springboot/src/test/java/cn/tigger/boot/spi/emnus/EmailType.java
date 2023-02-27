package cn.tigger.boot.spi.emnus;

import lombok.Getter;

import java.util.Optional;

/**
 * @author tigger
 * 2023/2/23 18:56
 **/
public enum EmailType {
    /**
     * 未知
     */
    UN_KNOWN(-1),
    ;
    @Getter
    private final Integer code;

    EmailType(Integer code) {
        this.code = code;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<EmailType> getByCode(Integer code) {
        for (EmailType value : values()) {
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
    public static EmailType validCode(Integer code) {
        Optional<EmailType> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new RuntimeException("异常"));
    }
}
