package cn.tigger.boot.core.retry.dynamic_ds.annotation;

import cn.tigger.boot.core.retry.dynamic_ds.DynamicDataSouceType;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * 数据源注解
 *
 * @author tigger
 * 2023/3/2 9:26
 **/
@Documented
@Target({METHOD, TYPE})
@Retention(RUNTIME)
public @interface DataSource {

    /**
     * 数据源类型
     */
    DynamicDataSouceType value();

}
