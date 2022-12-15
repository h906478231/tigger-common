package cn.tigger.base.validate;

import cn.tigger.base.validate.annotion.ListValue;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * ValueCheck校验注解实现
 *
 * @author hu
 * 2022/3/23 10:45
 **/
public class ListValueConstraintValidator implements ConstraintValidator<ListValue, String> {

    private final Set<String> set = new HashSet<>();
    private boolean requireFlag;

    @Override
    public void initialize(ListValue constraintAnnotation) {
        requireFlag = constraintAnnotation.required();
        String[] vals = constraintAnnotation.vals();
        set.addAll(Arrays.asList(vals));
    }

    /**
     * @param value   提交过来需要检验的值
     * @param context
     * @return
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        boolean emptyFlag = value == null || "".equals(value.trim());
        if (!requireFlag && emptyFlag) {
            return true;
        }
        return set.contains(value);
    }
}
