package cn.tigger.ddd.demo.domain.shared;

import lombok.Getter;

/**
 * 领域异常基类
 * <p>所有领域层业务异常的基类，携带错误码和错误信息</p>
 */
@Getter
public class DomainException extends RuntimeException {

    /** 错误码 */
    private final String code;

    public DomainException(String code, String message) {
        super(message);
        this.code = code;
    }
}
