package cn.tigger.boot.core.threat_pool;

import lombok.Data;

/**
 * 公共线程池配置参数
 *
 * @author tigger
 * 2023/2/27 14:26
 **/
@Data
public class CommonThreadParam {

    /**
     * 核心线程数
     */
    private Integer corePoolSize;
    /**
     * 最大线程数
     */
    private Integer maxPoolSize;
    /**
     * 队列容量
     */
    private Integer queueCapacity;
    /**
     * 活跃时间
     */
    private Integer keepAliveSecond;

}
