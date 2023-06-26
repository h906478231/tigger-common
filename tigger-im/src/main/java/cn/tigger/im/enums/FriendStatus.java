package cn.tigger.im.enums;

import cn.tigger.im.core.exception.ResException;
import lombok.Getter;

import java.util.Optional;

/**
 * 关系状态
 *
 * @author tigger
 * 2023/6/8 17:08
 **/
public enum FriendStatus {
    /**
     * 双向好友
     */
    NORMAL(1),
    /**
     * 主动删除
     */
    DELETE(2),
    /**
     * 主动拉黑
     */
    BLACK(4),
    /**
     * 被删除
     */
    BE_DELETE(8 + NORMAL.code),
    /**
     * 被拉黑
     */
    BE_BLACK(16 + NORMAL.code),
    ;
    @Getter
    private final Integer code;

    FriendStatus(Integer code) {
        this.code = code;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<FriendStatus> getByCode(Integer code) {
        for (FriendStatus value : values()) {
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
    public static FriendStatus validCode(Integer code) {
        Optional<FriendStatus> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new ResException("关系状态异常"));
    }
}
