package cn.tigger.base.util;

import org.slf4j.MDC;

/**
 * 线程隔离参数变量工具类
 *
 * @author tigger
 * 2022/8/3 17:54
 **/
public class MdcUtil {


    public static void setTraceId(String traceId) {
        MDC.put("traceId", traceId);
    }

    public static String getTraceId() {
        return MDC.get("traceId");
    }

}
