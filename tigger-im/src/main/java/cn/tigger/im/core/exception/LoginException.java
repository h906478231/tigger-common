package cn.tigger.im.core.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录异常
 *
 * @author tigger
 * 2023/6/9 10:09
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class LoginException extends RuntimeException {
    public LoginException(String message) {
        super(message);
    }
}
