package cn.tigger.boot.core.config.thread;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 线程池属性配置类
 *
 * @author tigger
 * 2023/2/27 14:15
 **/
@Data
@Component
@ConfigurationProperties(prefix = "custom.thread")
public class ThreadPoolProperties {

    /**
     * 公共线程池
     */
    private CommonThreadParam common;

    /**
     * eim 线程池
     */
    private CommonThreadParam eim;

    /**
     * 工单线程池
     */
    private CommonThreadParam order;

}
