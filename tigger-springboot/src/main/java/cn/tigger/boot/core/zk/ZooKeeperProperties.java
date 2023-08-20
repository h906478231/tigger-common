package cn.tigger.boot.core.zk;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "zookeeper")
@Data
public class ZooKeeperProperties {
    private String connectString;
    private int sessionTimeout;
    private int connectionTimeout;
}