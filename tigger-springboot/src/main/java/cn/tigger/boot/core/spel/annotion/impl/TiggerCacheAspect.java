package cn.tigger.boot.core.spel.annotion.impl;

import cn.hutool.core.util.StrUtil;
import cn.tigger.boot.core.spel.annotion.MethodRootObject;
import cn.tigger.boot.core.spel.annotion.TiggerCache;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * apect
 *
 * @author tigger
 * 2023/4/12 18:16
 **/
@Component
@Slf4j
@Aspect
@AllArgsConstructor
public class TiggerCacheAspect {

    /**
     * 本地map cache
     */
    private static final Map<String, String> LOCAL_CACHE_MAP = new HashMap<>();


    /**
     * 计算上下文
     */
    private final StandardEvaluationContext context;

    @Pointcut("@annotation(cn.tigger.boot.core.spel.annotion.TiggerCache) || @within(cn.tigger.boot.core.spel.annotion.TiggerCache)")
    public void pointcut() {
    }


    @Around("pointcut()")
    public ResponseEntity<String> around(ProceedingJoinPoint joinPoint) throws Throwable {
        //获取方法，此处可将signature强转为MethodSignature
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // 构造跟对象
        MethodRootObject rootObject = buildRootObject(joinPoint);

        TiggerCache annotation = method.getAnnotation(TiggerCache.class);
        if (null == annotation || StringUtils.isBlank(annotation.value())) {
            return process(joinPoint);
        }
        String key = getValue(rootObject, annotation);
        log.info("key: {}", key);

        // pre process
        String result = beforeHandle(key);
        // 存在结果直接返回,不执行方法
        if (StrUtil.isNotBlank(result)) {
            log.info("exist cache result, result: {}, values: {}", key, key);
            return ResponseEntity.ok(result);
        }

        // process method
        ResponseEntity<String> responseEntity = (ResponseEntity<String>) joinPoint.proceed();

        // cache result
        afterHandle(key, responseEntity.getBody());

        return responseEntity;
    }

    private String getValue(MethodRootObject rootObject, TiggerCache annotation) {
        context.setRootObject(rootObject);
        SpelExpressionParser parser = new SpelExpressionParser();
        Expression expression = parser.parseExpression(annotation.value());
        String parserResult = (String) expression.getValue(context);
        return parserResult;
    }


    private String beforeHandle(String key) {
        return LOCAL_CACHE_MAP.get(key);
    }

    private void afterHandle(String key, String parserResult) {
        LOCAL_CACHE_MAP.put(key, parserResult);
    }


    /**
     * 构建跟对象
     *
     * @param joinPoint 连接点
     * @return rootObject
     */
    private MethodRootObject buildRootObject(ProceedingJoinPoint joinPoint) {
        MethodRootObject methodRootObject = new MethodRootObject();
        methodRootObject.setArgs(joinPoint.getArgs());
        methodRootObject.setTarget(joinPoint.getTarget());
        return methodRootObject;
    }

    private ResponseEntity process(ProceedingJoinPoint joinPoint) throws Throwable {
        return (ResponseEntity) joinPoint.proceed();
    }
}
