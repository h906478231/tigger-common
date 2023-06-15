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
    NOT_LOGIN(-999, "请先登录"),
    PARAM_ERROR(801, "参数缺失");
    @Getter
    private final long code;
    @Getter
    private final String msg;

    ErrorEnums(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }


    @Override
    public long getCode() {
        return ErrorEnums.this.getCode();
    }

    @Override
    public String getMsg() {
        return ErrorEnums.this.getMsg();
    }
}
