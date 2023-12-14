package cn.tigger.boot.core.zk;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.recipes.locks.InterProcessMutex;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class CuratorDistributedLock {
    private final CuratorFramework curatorFramework;

    @Autowired
    public CuratorDistributedLock(CuratorFramework curatorFramework) {
        this.curatorFramework = curatorFramework;
    }

    public void acquireLock(String lockPath) throws Exception {
        InterProcessMutex lock = new InterProcessMutex(curatorFramework, lockPath);

        if (!lock.acquire(10, TimeUnit.SECONDS)) {
            throw new RuntimeException("Failed to acquire lock");
        }
    }

    public void releaseLock(String lockPath) throws Exception {
        InterProcessMutex lock = new InterProcessMutex(curatorFramework, lockPath);

        if (lock.isAcquiredInThisProcess()) {
            lock.release();
        }
    }
}