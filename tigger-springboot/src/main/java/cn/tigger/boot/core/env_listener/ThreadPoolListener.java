package cn.tigger.boot.core.env_listener;

import cn.tigger.boot.core.env_listener.exception.EnvException;
import cn.tigger.boot.core.env_listener.thread.ThreadPoolListenerParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 线程池env监听者
 *
 * @author tigger
 * 2023/3/2 16:24
 **/
@Component
public class ThreadPoolListener implements EnvListener {

    @Autowired
    private Map<String, ThreadPoolTaskExecutor> executors = new HashMap<>();

    @Override
    public void notice(ListenerParam param) {
        List<ThreadPoolListenerParam.ThreadPoolParam> threadPoolParamList = ((ThreadPoolListenerParam) param).getParam();
        for (ThreadPoolListenerParam.ThreadPoolParam threadPoolParam : threadPoolParamList) {
            ThreadPoolTaskExecutor taskExecutor = executors.get(threadPoolParam.getThreadName());
            if (taskExecutor == null) {
                throw new EnvException("找不到线程池");
            }
            threadPoolParam.reBuild(taskExecutor);
        }
    }

    @Override
    public boolean support(ListenerParam param) {
        if (param instanceof ThreadPoolListenerParam) {
            return true;
        }
        return false;
    }

}
