package cn.tigger.boot.core.spel.annotion.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.boot.core.spel.annotion.MethodRootObject;
import cn.tigger.boot.core.spel.annotion.PreAuthorize;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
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
public class PreAuthorizeAspect {

    private static
    final Map<String, String> MAP = new HashMap<>();

    @Pointcut("@annotation(cn.tigger.boot.core.spel.annotion.PreAuthorize)")
    public void pointcut() {
    }


    @Around("pointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        //获取方法，此处可将signature强转为MethodSignature
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        MethodRootObject rootObject = buildRootObject(joinPoint);

        PreAuthorize annotation = method.getAnnotation(PreAuthorize.class);
        StandardEvaluationContext context = SpringUtil.getBean("integrationEvaluationContext", StandardEvaluationContext.class);
        context.setRootObject(rootObject);
        SpelExpressionParser parser = new SpelExpressionParser();
        Expression expression = parser.parseExpression(annotation.value());
        String parserResult = (String) expression.getValue();
        log.info("parserResult: {}", parserResult);

        String result = beforeHandle(parserResult);
        // 存在结果直接返回,不执行方法
        if (StrUtil.isNotBlank(result)) {
            return result;
        }

        String proceed = (String) joinPoint.proceed();

        // 保存结果到redis
        afterHandle(proceed);

        return proceed;
    }


    private String beforeHandle(String parserResult) {
        return MAP.get(parserResult);
    }

    private void afterHandle(String parserResult) {
        MAP.put(parserResult, parserResult);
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


}
