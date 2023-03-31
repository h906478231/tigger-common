package cn.tigger.boot;

import cn.tigger.boot.core.ttl.CustomTtlThreadPoolTaskExecutor;
import com.alibaba.ttl.TransmittableThreadLocal;
import org.junit.jupiter.api.Test;

/**
 * 线程池线程间数据传递测试
 *
 * @author tigger
 * 2023/3/31 11:02
 **/
@test
public class TtlTest {
    private static final TransmittableThreadLocal<String> TRANSMITTABLE_THREAD_LOCAL = new TransmittableThreadLocal<>();

    private static final CustomTtlThreadPoolTaskExecutor executor = new CustomTtlThreadPoolTaskExecutor();

    public static final Runnable runnable = () -> {
        System.out.println("Thread.currentThread() = " + Thread.currentThread());
        System.out.println("executor = " + TRANSMITTABLE_THREAD_LOCAL.get());
        TRANSMITTABLE_THREAD_LOCAL.set(Thread.currentThread().getName());
        executor.submit(TtlTest.runnable2);
    };

    public static final Runnable runnable2 = () -> {
        System.out.println("Thread.currentThread() = " + Thread.currentThread());
        System.out.println("executor = " + TRANSMITTABLE_THREAD_LOCAL.get());
        TRANSMITTABLE_THREAD_LOCAL.set(Thread.currentThread().getName());
        executor.submit(TtlTest.runnable);
    };


    static {
        executor.setCorePoolSize(50);
        executor.initialize();
    }


    @Test
    public void testTtl() {
        TRANSMITTABLE_THREAD_LOCAL.set("1");
        System.out.println("Thread.currentThread() = " + Thread.currentThread());
        System.out.println("executor = " + TRANSMITTABLE_THREAD_LOCAL.get());
        executor.execute(runnable);

    }


}
