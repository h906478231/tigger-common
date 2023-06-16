package cn.tigger.im.enums;

import cn.tigger.im.core.exception.ResException;
import lombok.Getter;

import java.util.Optional;

/**
 * 群成员类型
 *
 * @author tigger
 * 2023/6/8 17:23
 **/
public enum RoomMemberType {
    /**
     * 群成员
     */
    MEMBER(1),
    /**
     * 管理员
     */
    MANAGER(2),
    /**
     * 群主
     */
    OWNER(3),
    ;
    @Getter
    private final Integer code;

    RoomMemberType(Integer code) {
        this.code = code;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<RoomMemberType> getByCode(Integer code) {
        for (RoomMemberType value : values()) {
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
    public static RoomMemberType validCode(Integer code) {
        Optional<RoomMemberType> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new ResException("群成员类型异常"));
    }
}
