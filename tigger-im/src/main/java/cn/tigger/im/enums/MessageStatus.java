package cn.tigger.im.enums;

import lombok.Getter;

import java.util.Optional;

/**
 * 消息状态
 *
 * @author tigger
 * 2023/6/28 10:27
 **/
public enum MessageStatus {
    /**
     * 失败
     */
    FAILED(2),
    /**
     * 成功
     */
    SUCCESS(1),

    ;
    @Getter
    private final Integer code;

    MessageStatus(Integer code) {
        this.code = code;
    }

    /**
     * 根据类型获取枚举OP
     *
     * @param code 类型code
     * @return Optional
     */
    public static Optional<MessageStatus> getByCode(Integer code) {
        for (MessageStatus value : values()) {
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
    public static MessageStatus validCode(Integer code) {
        Optional<MessageStatus> typeOp = getByCode(code);
        return typeOp.orElseThrow(() -> new RuntimeException("消息状态异常"));
    }
}
