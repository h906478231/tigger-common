package cn.tigger.wechatbatch.config;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 *
 * @author tigger
 * 2024/9/20 0:58
 **/
@ConfigurationProperties(prefix = "spring.redis")
@Component
@Data
@NoArgsConstructor
public class RedisProperties {

    private RedisInfo read;

    private RedisInfo write;

}
