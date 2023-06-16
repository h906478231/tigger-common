package cn.tigger.im.core.exception;

import cn.tigger.im.common.ErrorEnums;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 响应异常
 *
 * @author tigger
 * 2023/6/16 14:22
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class ResException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private long code;
    private String msg;


    public ResException(ErrorEnums errorEnums) {
        super(errorEnums.getMsg());
        this.code = errorEnums.getCode();
        this.msg = errorEnums.getMsg();
    }

    public ResException(String message) {
        super(message);
        this.msg = ErrorEnums.SYS_ERROR.getMsg();
        this.code = ErrorEnums.SYS_ERROR.getCode();
    }
}
