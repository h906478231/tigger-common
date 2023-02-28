package cn.tigger.boot.core.config.thread;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 类名: 线程池管理类
 *
 * @author : silver_chariot
 * @date : 2022/6/16 13:50
 */
@Component
@Slf4j
@Configuration
public class ThreadPoolManager {


    /**
     * 通用线程池执行器
     *
     * @return executor
     */
    @Bean("commonTaskExecutor")
    @Primary
    public ThreadPoolTaskExecutor commonTaskExecutor(ThreadPoolProperties properties) {
        return init(properties.getCommon(), "common");
    }

    /**
     * 创建工单线程池执行器
     *
     * @return executor
     */
    @Bean("receiveEimExecutor")
    public ThreadPoolTaskExecutor receiveEimExecutor(ThreadPoolProperties properties) {
        return init(properties.getEim(), "eim");
    }

    /**
     * 更新工单线程池执行器
     *
     * @return executor
     */
    @Bean("receiveOrderExecutor")
    public ThreadPoolTaskExecutor receiveOrderExecutor(ThreadPoolProperties properties) {
        return init(properties.getOrder(), "order");
    }


    /**
     * 构建线程池
     *
     * @param poolNamePrefix 线程池名前缀
     * @return {@link ThreadPoolTaskExecutor}
     */
    public ThreadPoolTaskExecutor init(CommonThreadParam config, String poolNamePrefix) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        //  完成任务自动关闭 , 默认为false
        executor.setWaitForTasksToCompleteOnShutdown(true);
        //  核心线程超时退出，默认为false
        executor.setAllowCoreThreadTimeOut(true);
        //核心线程池大小
        executor.setCorePoolSize(config.getCorePoolSize());
        //最大线程数
        executor.setMaxPoolSize(config.getMaxPoolSize());
        //队列容量
        executor.setQueueCapacity(config.getQueueCapacity());
        //活跃时间
        executor.setKeepAliveSeconds(config.getKeepAliveSecond());
        construct(executor, poolNamePrefix);
        return executor;
    }

    /**
     * 构建线程池执行器
     *
     * @param executor   初始化后的执行器
     * @param namePrefix 线程名称前缀,如传getContact,线程名前缀则为 getContactThread-threadId
     * @return {@link ThreadPoolTaskExecutor}
     */
    public ThreadPoolTaskExecutor construct(ThreadPoolTaskExecutor executor, String namePrefix) {
        //线程名字前缀
        executor.setThreadNamePrefix(namePrefix + "Thread-%d");
        log.info("[" + namePrefix + "-thread-pool] init success ..., param: {}", executor);
        // setRejectedExecutionHandler：当pool已经达到max size的时候，如何处理新任务
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        ThreadFactory threadFactory = new ThreadFactoryBuilder().setNameFormat(namePrefix + "Thread-%d")
                .setUncaughtExceptionHandler(
                        (Thread t, Throwable e) ->
                                log.error("[" + namePrefix + "-thread-pool]thread pool error occurs:{}", ExceptionUtils.getStackTrace(e)))
                .build();
        executor.setThreadFactory(threadFactory);
        executor.initialize();
        return executor;
    }

}
