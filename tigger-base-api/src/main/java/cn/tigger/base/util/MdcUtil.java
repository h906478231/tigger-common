package cn.tigger.base.util;

import cn.tigger.base.constants.LockBizConstant;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

/**
 * 线程隔离参数变量工具类
 *
 * @author tigger
 * 2022/8/3 17:54
 **/
@Slf4j
public class MdcUtil {



    public static String getTraceId() {
        return MDC.get(LockBizConstant.TRACE_ID);
    }

    public static void setTraceId(String traceId) {
        MDC.put(LockBizConstant.TRACE_ID, traceId);
    }

    public static String getLockTraceId() {
        return MDC.get(LockBizConstant.LOCK_TRACE_ID);
    }

    public static void setLockTraceId(String traceId) {
        MDC.put(LockBizConstant.LOCK_TRACE_ID, traceId);
    }

    public static void removeTraceId() {
        try {
            MDC.remove(LockBizConstant.TRACE_ID);
        } catch (IllegalArgumentException e) {
            log.info("[移除traceId], 异常: {}", e.getMessage());
        }
    }

    public static void removeLockTraceId() {
        try {
            MDC.remove(LockBizConstant.LOCK_TRACE_ID);
        } catch (IllegalArgumentException e) {
            log.info("[移除lockTraceId], 异常: {}", e.getMessage());
        }
    }

    /**
     * 线程存储的账号类型
     */
    public static Integer getAccountType() {
        String typeStr = MDC.get(LockBizConstant.ACCOUNT_TYPE_MQ_PROPERTIES);
        return Integer.parseInt(typeStr);
    }

    /**
     * 设置线程存储的账号类型
     */
    public static void setAccountType(Integer accountType) {
        MDC.put(LockBizConstant.ACCOUNT_TYPE_MQ_PROPERTIES, accountType.toString());
    }


}
