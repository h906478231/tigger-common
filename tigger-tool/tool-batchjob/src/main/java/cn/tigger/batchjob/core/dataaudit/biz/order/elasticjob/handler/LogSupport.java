package cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.handler;

import com.xxl.job.core.context.XxlJobHelper;

/**
 * 日志支持类
 */
public interface LogSupport {

    void info(String format, Object... arguments);

    /**
     * 打印 slf4j 和xxlJob的ERROR 日志
     *
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    void error(String format, Object... arguments);
}
