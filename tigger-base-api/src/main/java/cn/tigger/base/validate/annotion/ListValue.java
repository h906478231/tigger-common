package cn.tigger.base.validate.annotion;

import cn.tigger.base.validate.ListValueConstraintValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 校验字符串
 *
 * @author hu
 * 2022/3/23 10:44
 **/
@Target(value = {ElementType.FIELD})//目标对象
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Constraint( // 指定校验器类型
        validatedBy = {ListValueConstraintValidator.class}
)
public @interface ListValue {
    String message() default "请输入争正确的vals";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String[] vals() default {};

    boolean required() default false;
}