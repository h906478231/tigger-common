package cn.tigger.boot.core.zk;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author tigger
 * 2023/8/20 22:02
 **/
@Configuration
public class ZkConfig {

    @Bean
    public CuratorFramework curatorFramework(ZooKeeperProperties zooKeeperProperties) {
        return CuratorFrameworkFactory.newClient(
                zooKeeperProperties.getConnectString(),
                zooKeeperProperties.getSessionTimeout(),
                zooKeeperProperties.getConnectionTimeout(),
                new ExponentialBackoffRetry(1000, 3));
    }
}
