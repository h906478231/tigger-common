package cn.tigger.boot.core.retry.dynamic_ds;

import cn.tigger.boot.core.retry.dynamic_ds.annotation.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 数据源AOP
 *
 * @author tigger
 * 2023/3/2 9:46
 **/
@Slf4j
@Component
@Aspect
public class DataSourceAop {


    @Pointcut(value = "@annotation(cn.tigger.boot.core.retry.dynamic_ds.annotation.DataSource)")
    public void dataSourcePointCut() {
    }


    @Around(value = "dataSourcePointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        DataSource dataSource = getDataSource(point);

        if (dataSource != null) {
            DynamicDataSourceHolder.put(dataSource.value().getCode());
            log.info("切换数据源: {}", dataSource.value().getCode());
        }

        try {
            return point.proceed();
        } finally {
            DynamicDataSourceHolder.clear();
        }

    }

    /**
     * 获取需要切换的数据源
     */
    public DataSource getDataSource(ProceedingJoinPoint point) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        DataSource dataSource = AnnotationUtils.findAnnotation(signature.getMethod(), DataSource.class);
        if (Objects.nonNull(dataSource)) {
            return dataSource;
        }

        return AnnotationUtils.findAnnotation(signature.getDeclaringType(), DataSource.class);
    }
}
