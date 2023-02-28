package cn.tigger.boot.core.config.thread;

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
    private int corePoolSize = 50;
    /**
     * 最大线程数
     */
    private int maxPoolSize = 200;
    /**
     * 队列容量
     */
    private int queueCapacity = 1000;
    /**
     * 活跃时间
     */
    private int keepAliveSecond = 300;

}
