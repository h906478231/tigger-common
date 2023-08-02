package cn.tigger.im.core.ws;

import cn.tigger.im.core.exception.ResException;
import lombok.Getter;

import java.util.Optional;

/**
 * socket事件类型
 *
 * @author tigger
 * 2023/6/16 11:24
 **/
public enum SocketEventType {
    /**
     * 接受好友消息事件
     */
    PUSH_MESSAGE(1, "receiveMessage"),
    RECEIVE_SESSION_MESSAGE(2, "receiveSessionMessage"),
    PUSH_ADD_FRIEND_REQ(3, "receiveAddFriendReq"),
    PUSH_AGREE_FRIEND(4, "receiveAgreeFriend"),
    ;
    @Getter
    private final Integer code;

    @Getter
    private final String eventName;

    SocketEventType(Integer code, String eventName) {
        this.code = code;
        this.eventName = eventName;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<SocketEventType> getByCode(Integer code) {
        for (SocketEventType value : values()) {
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
    public static SocketEventType validCode(Integer code) {
        Optional<SocketEventType> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new ResException("socket事件类型异常"));
    }
}
