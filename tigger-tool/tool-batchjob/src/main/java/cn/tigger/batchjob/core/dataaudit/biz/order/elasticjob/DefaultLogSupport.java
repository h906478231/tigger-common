package cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob;

import cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.handler.LogSupport;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * 日志支持类
 */
@Slf4j
@Data
public class DefaultLogSupport implements LogSupport {


    @Override
    public void info(String format, Object... arguments) {
        log.info(format, arguments);
    }

    @Override
    public void error(String format, Object... arguments) {
        log.error(format, arguments);
    }
}
