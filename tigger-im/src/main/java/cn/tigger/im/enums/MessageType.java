package cn.tigger.im.enums;

import lombok.Getter;

import java.util.Optional;

/**
 * 消息类型枚举
 *
 * @author tigger
 * 2023/6/25 14:38
 **/
public enum MessageType {
    /**
     * 文本
     */
    TEXT(1, null),
    /**
     * 图片
     */
    IMAGE(2, null),
    /**
     * 文件
     */
    FILE(3, null),
    /**
     * 视频
     */
    VIDEO(4, null),
    /**
     * 语音消息
     */
    VOICE(5, null),
    /**
     * 名片消息
     */
    ID_CARD(6, null),
    /**
     * 小程序
     */
    MINI_PROGRAM(7, null),
    /**
     * 链接
     */
    LINK(8, null),

    /**
     * 地址消息
     */
    LOCATION(9, null),
    /**
     * 系统消息 - 群成员邀请
     */
    SYSTEM_INVITE_ROOM_MEMBER(100, SysMessageType.INVITE.getCode()),
    SYSTEM_BE_DELETE_FRIEND(101, SysMessageType.INVITE.getCode()),
    SYSTEM_BE_BLACK_FRIEND(102, SysMessageType.INVITE.getCode()),
    ;

    @Getter
    private final Integer code;
    @Getter
    private final Integer subCode;

    MessageType(Integer code, Integer subCode) {
        this.code = code;
        this.subCode = subCode;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<MessageType> getByCode(Integer code) {
        for (MessageType value : values()) {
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
    public static MessageType validCode(Integer code) {
        Optional<MessageType> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new RuntimeException("消息类型枚举异常"));
    }

    /**
     * 系统消息子类型
     */
    public enum SysMessageType {
        /**
         * 邀请群成员
         */
        INVITE(1),
        ;
        @Getter
        private final Integer code;

        SysMessageType(Integer code) {
            this.code = code;
        }

        /**
         * 根据类型获取枚举OP
         *
         * @param code 类型code
         * @return Optional
         */
        public static Optional<SysMessageType> getByCode(Integer code) {
            for (SysMessageType value : values()) {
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
        public static SysMessageType validCode(Integer code) {
            Optional<SysMessageType> typeOp = getByCode(code);
            return typeOp.orElseThrow(() -> new RuntimeException("系统消息类型异常"));
        }
    }
}
