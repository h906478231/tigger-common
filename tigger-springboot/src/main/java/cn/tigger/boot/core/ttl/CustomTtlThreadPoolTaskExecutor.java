package cn.tigger.boot.core.ttl;

import com.alibaba.ttl.TtlCallable;
import com.alibaba.ttl.TtlRunnable;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;

/**
 * 封装了TTL的自定义线程池执行器
 *
 * @author tigger
 * 2023/3/31 10:51
 **/
public class CustomTtlThreadPoolTaskExecutor extends ThreadPoolTaskExecutor {

    public CustomTtlThreadPoolTaskExecutor() {
    }

    /**
     * 重写执行任务方法,使用{@link TtlRunnable}保证ttl的值线程传递不丢失
     *
     * @param task the {@code Runnable} to execute (never {@code null})
     */
    @Override
    public void execute(Runnable task) {
        super.execute(TtlRunnable.get(task));
    }

    /**
     * 重写提交任务方法,使用{@link TtlRunnable}保证ttl的值线程传递不丢失
     *
     * @param task the {@code Runnable} to execute (never {@code null})
     * @return a Future representing pending completion of the task
     */
    @Override
    public Future<?> submit(Runnable task) {
        return super.submit(TtlRunnable.get(task));
    }

    /**
     * 重写提交任务方法,使用{@link TtlCallable}保证ttl的值线程传递不丢失
     *
     * @param task the {@code Callable} to execute (never {@code null})
     * @return a Future representing pending completion of the task
     */
    @Override
    public <T> Future<T> submit(Callable<T> task) {
        return super.submit(TtlCallable.get(task));
    }

}
