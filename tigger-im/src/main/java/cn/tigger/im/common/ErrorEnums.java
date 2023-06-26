package cn.tigger.im.common;

import com.baomidou.mybatisplus.extension.api.IErrorCode;
import lombok.Getter;

/**
 * 错误枚举
 *
 * @author tigger
 * 2023/6/14 16:00
 **/
public enum ErrorEnums implements IErrorCode {
    /**
     * 未知
     */
    SYS_ERROR(-1, "系统异常"),
    OK(-1, "OK"),
    SUCCESS(200, "请求成功"),
    NOT_LOGIN(401, "请先登录"),
    PARAM_ERROR(801, "参数缺失"),
    SESSION_ERROR(802, "会话异常"),
    USER_NOT_EXIST(803, "用户不存在"),
    ILLEGAL_REQUEST(500, "非法请求");
    @Getter
    private final long bizCode;
    @Getter
    private final String message;

    ErrorEnums(long bizCode, String message) {
        this.bizCode = bizCode;
        this.message = message;
    }

    @Override
    public long getCode() {
        return ErrorEnums.this.getBizCode();
    }

    @Override
    public String getMsg() {
        return ErrorEnums.this.getMessage();
    }
}
