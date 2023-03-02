package cn.tigger.boot.core.druid.dynamic_ds;

import lombok.Getter;

import java.util.Optional;

/**
 * 动态数据源类型
 *
 * @author tigger
 * 2023/3/2 9:24
 **/
public enum DynamicDataSouceType {
    /**
     * 未知
     */
    HOT("hot"),
    CODE("cold"),
    ;
    @Getter
    private final String code;

    DynamicDataSouceType(String code) {
        this.code = code;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<DynamicDataSouceType> getByCode(String code) {
        for (DynamicDataSouceType value : values()) {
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
    public static DynamicDataSouceType validCode(String code) {
        Optional<DynamicDataSouceType> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new RuntimeException("动态数据源类型异常"));
    }
}
