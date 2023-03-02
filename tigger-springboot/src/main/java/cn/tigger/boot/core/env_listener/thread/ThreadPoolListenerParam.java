package cn.tigger.boot.core.env_listener.thread;

import cn.tigger.boot.core.env_listener.ListenerParam;
import lombok.Data;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;

/**
 * @author tigger
 * 2023/3/2 16:42
 **/
@Data
public class ThreadPoolListenerParam implements ListenerParam {

    private List<ThreadPoolParam> param;


    @Data
    public static class ThreadPoolParam {

        private String threadName;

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

        public void reBuild(ThreadPoolTaskExecutor taskExecutor) {
            if (this.corePoolSize != null) {
                taskExecutor.setCorePoolSize(this.corePoolSize);
            }
            if (this.maxPoolSize != null) {
                taskExecutor.setMaxPoolSize(this.maxPoolSize);
            }

            if (this.queueCapacity != null) {
                taskExecutor.setQueueCapacity(this.queueCapacity);
            }

            if (this.keepAliveSecond != null) {
                taskExecutor.setKeepAliveSeconds(this.keepAliveSecond);
            }
            taskExecutor.initialize();
        }
    }

}
